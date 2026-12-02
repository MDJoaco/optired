using System.Diagnostics;
using System.IO;
using System.Text;
using System.Windows;
using OptiRed.Models;

namespace OptiRed.Integration
{
    internal class GeneradorRutas
    {
        private readonly object _comandoLock = new();
        private readonly object _inicioLock = new();
        private readonly string _contenidos;
        private readonly string _ejecutable;
        private Process? _javaProcess;
        private Task? _inicioTask;
        private volatile bool _stopRequested;
        private bool _formatoMaquina;

        public GeneradorRutas(string contenidos, string ejecutable)
        {
            _contenidos = contenidos;
            _ejecutable = ejecutable;
        }

        public void Start()
        {
            lock (_inicioLock)
            {
                if (_stopRequested || Running() || (_inicioTask != null && !_inicioTask.IsCompleted))
                    return;

                _inicioTask = Task.Run(StartCore);
            }
        }

        private void StartCore()
        {
            _javaProcess?.Dispose();
            _javaProcess = null;

            try
            {
                string jarPath = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, _contenidos, _ejecutable);
                if (!File.Exists(jarPath))
                    throw new FileNotFoundException("Java executable not found.", jarPath);

                ProcessStartInfo startInfo = new ProcessStartInfo
                {
                    FileName = "java",
                    UseShellExecute = false,
                    CreateNoWindow = true,
                    RedirectStandardOutput = true,
                    RedirectStandardError = true,
                    RedirectStandardInput = true,
                    StandardInputEncoding = new UTF8Encoding(encoderShouldEmitUTF8Identifier: false),
                    StandardOutputEncoding = Encoding.UTF8,
                    StandardErrorEncoding = Encoding.UTF8
                };
                startInfo.ArgumentList.Add("-Duser.language=en");
                startInfo.ArgumentList.Add("-Duser.country=US");
                startInfo.ArgumentList.Add("-jar");
                startInfo.ArgumentList.Add(jarPath);

                _javaProcess = Process.Start(startInfo);
                if (_javaProcess == null)
                    throw new InvalidOperationException("Failed to start the Java process.");

                if (_stopRequested)
                {
                    StopProcess();
                    return;
                }

                _javaProcess.OutputDataReceived += (_, e) =>
                {
                    if (e.Data != null)
                        Debug.WriteLine(e.Data);
                };
                _javaProcess.BeginOutputReadLine();

                if (EstablecerFormatoMaquina() != 0)
                    throw new InvalidOperationException("Java did not accept the startup command 'formato maquina'.");
            }
            catch (Exception ex)
            {
                StopProcess();
                throw new InvalidOperationException("Failed to initialize the Java process. Ensure Java is installed and the bundled JAR is current.", ex);
            }
        }

        private void EnsureStarted()
        {
            Start();

            Task? startupTask;
            lock (_inicioLock)
                startupTask = _inicioTask;

            startupTask?.GetAwaiter().GetResult();
        }

        public bool Running()
        {
            lock (_comandoLock)
                return _javaProcess != null && !_javaProcess.HasExited;
        }

        public string Ayuda(string? comando = null)
        {
            EnsureStarted();

            if (string.IsNullOrWhiteSpace(comando))
                return string.Join(Environment.NewLine, EjecutarComando("ayuda"));

            if (comando.Any(char.IsWhiteSpace))
                throw new ArgumentException("Command names cannot contain whitespace.", nameof(comando));

            return string.Join(Environment.NewLine, EjecutarComando($"ayuda {comando}"));
        }

        public int CargarMapa(string camino)
        {
            return Cargar("mapa", camino, "map");
        }

        public int CargarViajes(string camino)
        {
            return Cargar("viajes", camino, "trips");
        }

        public int EstablecerFormato(bool maquina)
        {
            EnsureStarted();
            return EstablecerFormatoCore(maquina ? "maquina" : "humano");
        }

        public int GenerarRutas(string prioridad)
        {
            EnsureStarted();
            ArgumentException.ThrowIfNullOrWhiteSpace(prioridad);
            if (prioridad.Any(char.IsWhiteSpace))
                throw new ArgumentException("Priority must be a single command argument.", nameof(prioridad));

            string prioridadComando = prioridad.ToLowerInvariant() switch
            {
                "normal" => "normal",
                "menos-rutas" => "menos-rutas",
                "comodidad" => "comodidad",
                _ => throw new ArgumentOutOfRangeException(
                    nameof(prioridad),
                    prioridad,
                    "Use 'normal', 'menos-rutas', or 'comodidad'.")
            };

            if (!Running())
            {
                MessageBox.Show("The Java process is not running.");
                return 1;
            }

            try
            {
                IReadOnlyList<string> response = EjecutarComando($"generar {prioridadComando}");
                if (response.Contains("Rutas generadas correctamente!"))
                    return 0;

                MessageBox.Show(string.Join(Environment.NewLine, response));
                return 3;
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error communicating with Java process: {ex.Message}");
                return 2;
            }
        }

        

        public IReadOnlyList<CalleModel> ListarCalles() =>
            Listar("calles", CalleModel.ParseMachineRecord);

        public IReadOnlyList<PasajeroModel> ListarPasajeros() =>
            Listar("pasajeros", PasajeroModel.ParseMachineRecord);

        public IReadOnlyList<ViajeModel> ListarViajes() =>
            Listar("viajes", ViajeModel.ParseMachineRecord);

        public IReadOnlyList<RecorridoModel> ListarRecorridos() =>
            Listar("recorridos", RecorridoModel.ParseMachineRecord);

        private int Cargar(string tipo, string camino, string nombreTipo)
        {
            EnsureStarted();

            if (!Running())
            {
                MessageBox.Show("The Java process is not running.");
                return 1;
            }

            try
            {
                IReadOnlyList<string> response = EjecutarComando($"cargar {tipo} \"{camino}\"");
                if (response.Contains("Datos cargados correctamente!"))
                    return 0;

                MessageBox.Show($"Error loading {nombreTipo}:{Environment.NewLine}{string.Join(Environment.NewLine, response)}");
                return 3;
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Error communicating with Java process: {ex.Message}");
                return 2;
            }
        }

        private int EstablecerFormatoMaquina() => EstablecerFormatoCore("maquina");

        private int EstablecerFormatoCore(string formato)
        {
            if (!Running())
            {
                MessageBox.Show("The Java process is not running.");
                return 1;
            }

            try
            {
                IReadOnlyList<string> response = EjecutarComando($"formato {formato}");
                if (response.Contains($"Formato de salida establecido a: {formato}"))
                {
                    lock (_comandoLock)
                        _formatoMaquina = formato == "maquina";
                    return 0;
                }

                Debug.WriteLine(string.Join(Environment.NewLine, response));
                return 3;
            }
            catch (Exception ex)
            {
                Debug.WriteLine($"Error communicating with Java process: {ex}");
                return 2;
            }
        }

        private IReadOnlyList<T> Listar<T>(string tipo, Func<string, T> parse)
        {
            EnsureStarted();

            lock (_comandoLock)
            {
                if (EstablecerFormatoMaquina() != 0)
                    throw new InvalidOperationException($"Unable to set Java output to machine format before listing {tipo}.");

                return EjecutarComando($"listar {tipo}")
                    .Select(record =>
                    {
                        try
                        {
                            return parse(record);
                        }
                        catch (FormatException ex)
                        {
                            throw new FormatException($"Java returned an invalid machine-format record while listing {tipo}: {record}", ex);
                        }
                    })
                    .ToArray();
            }
        }

        private IReadOnlyList<string> EjecutarComando(string comando)
        {
            lock (_comandoLock)
            {
                if (_javaProcess == null || _javaProcess.HasExited)
                    throw new InvalidOperationException("The Java process is not running.");

                _javaProcess.StandardInput.WriteLine(comando);
                _javaProcess.StandardInput.Flush();

                List<string> output = [];
                string? line;
                while (true)
                {
                    try
                    {
                        line = _javaProcess.StandardError.ReadLineAsync()
                            .WaitAsync(TimeSpan.FromMinutes(2))
                            .GetAwaiter()
                            .GetResult();
                    }
                    catch (TimeoutException)
                    {
                        if (!_javaProcess.HasExited)
                            _javaProcess.Kill();
                        throw new TimeoutException($"Java did not complete '{comando}' within two minutes.");
                    }

                    if (line == null)
                        break;

                    string message = QuitarPrefijoLogger(line);
                    if (message.StartsWith("Consola iniciada.", StringComparison.Ordinal))
                        continue;

                    if (message == "__OPTired_COMMAND_COMPLETE__" ||
                        message.StartsWith("Tiempo de ejecuci", StringComparison.Ordinal))
                        return output;

                    output.Add(message);
                }

                throw new IOException($"Java process ended before completing '{comando}'.{Environment.NewLine}{string.Join(Environment.NewLine, output)}");
            }
        }

        private static string QuitarPrefijoLogger(string line)
        {
            int endOfPrefix = line.IndexOf("] ", StringComparison.Ordinal);
            return endOfPrefix < 0 ? line : line[(endOfPrefix + 2)..];
        }

        public void Stop()
        {
            _stopRequested = true;
            Process? javaProcess = Volatile.Read(ref _javaProcess);
            if (javaProcess != null)
            {
                try
                {
                    if (!javaProcess.HasExited)
                        javaProcess.Kill();
                }
                catch (InvalidOperationException)
                {
                }
                catch (System.ComponentModel.Win32Exception ex)
                {
                    Debug.WriteLine($"Error interrupting Java startup: {ex}");
                }
            }

            Task? startupTask;
            lock (_inicioLock)
                startupTask = _inicioTask;

            startupTask?.GetAwaiter().GetResult();
            StopProcess();
        }

        private void StopProcess()
        {
            lock (_comandoLock)
            {
                if (_javaProcess == null)
                    return;

                try
                {
                    if (Running())
                    {
                        _javaProcess.StandardInput.WriteLine("salir");
                        _javaProcess.StandardInput.Flush();
                        if (!_javaProcess.WaitForExit(5000))
                        {
                            _javaProcess.Kill();
                            _javaProcess.WaitForExit();
                        }
                    }
                }
                catch (Exception ex)
                {
                    Debug.WriteLine($"Error stopping Java process: {ex}");
                }
                finally
                {
                    _javaProcess.Dispose();
                    _javaProcess = null;
                }
            }
        }
    }
}
