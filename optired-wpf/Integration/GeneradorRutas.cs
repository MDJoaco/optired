using System.Diagnostics;
using System.IO;
using System.Text;
using OptiRed.Models;

namespace OptiRed.Integration
{
    internal sealed class GeneradorRutas
    {
        private const string CommandCompleteMarker = "__OPTIRED_COMANDO_FIN_";
        private static readonly TimeSpan CommandTimeout = TimeSpan.FromMinutes(2);

        private readonly object _commandLock = new();
        private readonly string _jarPath;
        private Process? _javaProcess;
        private bool _machineFormat;

        public GeneradorRutas(string contenidos, string ejecutable)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(contenidos);
            ArgumentException.ThrowIfNullOrWhiteSpace(ejecutable);

            _jarPath = Path.GetFullPath(
                Path.Combine(AppDomain.CurrentDomain.BaseDirectory, contenidos, ejecutable));
        }

        public void Start()
        {
            RunOnWorker(() =>
            {
                lock (_commandLock)
                    StartLocked();
            });
        }

        public bool Running()
        {
            lock (_commandLock)
                return IsRunningLocked();
        }

        public string Ayuda(string? comando = null)
        {
            if (!string.IsNullOrWhiteSpace(comando) && comando.Any(char.IsWhiteSpace))
                throw new ArgumentException("Command names cannot contain whitespace.", nameof(comando));

            string command = string.IsNullOrWhiteSpace(comando)
                ? "ayuda"
                : $"ayuda {comando}";
            return string.Join(Environment.NewLine, ExecuteCommand(command));
        }

        public int CargarMapa(string camino) => Cargar("mapa", camino, "map");

        public int CargarViajes(string camino) => Cargar("viajes", camino, "trips");

        public int EstablecerFormato(bool maquina)
        {
            return RunOnWorker(() =>
            {
                lock (_commandLock)
                {
                    StartLocked();

                    string formato = maquina ? "maquina" : "humano";
                    try
                    {
                        IReadOnlyList<string> response = ExecuteCommandLocked($"formato {formato}");
                        if (!response.Contains(
                                $"Formato de salida establecido a: {formato}",
                                StringComparer.Ordinal))
                        {
                            Debug.WriteLine(string.Join(Environment.NewLine, response));
                            return 3;
                        }

                        _machineFormat = maquina;
                        return 0;
                    }
                    catch (Exception ex) when (IsCommunicationError(ex))
                    {
                        Debug.WriteLine($"Error communicating with Java process: {ex}");
                        return 2;
                    }
                }
            });
        }

        public int GenerarRutas(string prioridad)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(prioridad);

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

            return RunStatusCommand(
                $"generar {prioridadComando}",
                "Rutas generadas correctamente!",
                "generating routes");
        }

        public IReadOnlyList<CalleModel> ListarCalles() =>
            Listar("calles", CalleModel.ParseMachineRecord);

        public IReadOnlyList<PasajeroModel> ListarPasajeros() =>
            Listar("pasajeros", PasajeroModel.ParseMachineRecord);

        public IReadOnlyList<ViajeModel> ListarViajes() =>
            Listar("viajes", ViajeModel.ParseMachineRecord);

        public IReadOnlyList<RecorridoModel> ListarRecorridos() =>
            Listar("recorridos", RecorridoModel.ParseMachineRecord);

        public void Stop()
        {
            RunOnWorker(() =>
            {
                lock (_commandLock)
                {
                    Process? process = _javaProcess;
                    if (process == null)
                        return;

                    try
                    {
                        if (!process.HasExited)
                        {
                            try
                            {
                                ExecuteCommandLocked("salir");
                            }
                            catch (Exception ex) when (IsCommunicationError(ex))
                            {
                                Debug.WriteLine($"Error sending the Java shutdown command: {ex}");
                            }

                            if (!process.HasExited && !process.WaitForExit(5000))
                            {
                                process.Kill(entireProcessTree: true);
                                process.WaitForExit();
                            }
                        }
                    }
                    catch (Exception ex) when (IsCommunicationError(ex))
                    {
                        Debug.WriteLine($"Error stopping Java process: {ex}");
                        if (!process.HasExited)
                        {
                            process.Kill(entireProcessTree: true);
                            process.WaitForExit();
                        }
                    }
                    finally
                    {
                        process.Dispose();
                        _javaProcess = null;
                        _machineFormat = false;
                    }
                }
            });
        }

        private int Cargar(string tipo, string camino, string nombreTipo)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(camino);
            string path = Path.GetFullPath(camino);
            if (path.Contains('"') || path.Contains('\r') || path.Contains('\n'))
                throw new ArgumentException("The file path cannot contain quotes or line breaks.", nameof(camino));

            return RunStatusCommand(
                $"cargar {tipo} \"{path}\"",
                "Datos cargados correctamente!",
                $"loading {nombreTipo}");
        }

        private int RunStatusCommand(string command, string successMessage, string action)
        {
            try
            {
                IReadOnlyList<string> response = ExecuteCommand(command);
                if (response.Contains(successMessage, StringComparer.Ordinal))
                    return 0;

                Debug.WriteLine(
                    $"Java reported an error while {action}:{Environment.NewLine}{string.Join(Environment.NewLine, response)}");
                return 3;
            }
            catch (Exception ex) when (IsCommunicationError(ex))
            {
                Debug.WriteLine($"Error communicating with Java while {action}: {ex}");
                return 2;
            }
        }

        private IReadOnlyList<T> Listar<T>(string tipo, Func<string, T> parse)
        {
            return RunOnWorker(() =>
            {
                lock (_commandLock)
                {
                    StartLocked();
                    if (!_machineFormat)
                        SetMachineFormatLocked();

                    return ExecuteCommandLocked($"listar {tipo}")
                        .Select(record =>
                        {
                            try
                            {
                                return parse(record);
                            }
                            catch (FormatException ex)
                            {
                                throw new FormatException(
                                    $"Java returned an invalid machine-format record while listing {tipo}: {record}",
                                    ex);
                            }
                        })
                        .ToArray();
                }
            });
        }

        private IReadOnlyList<string> ExecuteCommand(string command)
        {
            return RunOnWorker(() =>
            {
                lock (_commandLock)
                {
                    StartLocked();
                    return ExecuteCommandLocked(command);
                }
            });
        }

        private static void RunOnWorker(Action action) =>
            Task.Factory.StartNew(
                    action,
                    CancellationToken.None,
                    TaskCreationOptions.LongRunning,
                    TaskScheduler.Default)
                .GetAwaiter()
                .GetResult();

        private static T RunOnWorker<T>(Func<T> action) =>
            Task.Factory.StartNew(
                    action,
                    CancellationToken.None,
                    TaskCreationOptions.LongRunning,
                    TaskScheduler.Default)
                .GetAwaiter()
                .GetResult();

        private void StartLocked()
        {
            if (IsRunningLocked())
                return;

            DisposeProcessLocked();
            if (!File.Exists(_jarPath))
                throw new FileNotFoundException("Java executable not found.", _jarPath);

            ProcessStartInfo startInfo = new()
            {
                FileName = "java",
                WorkingDirectory = AppDomain.CurrentDomain.BaseDirectory,
                UseShellExecute = false,
                CreateNoWindow = true,
                RedirectStandardOutput = true,
                RedirectStandardError = true,
                RedirectStandardInput = true,
                StandardInputEncoding = new UTF8Encoding(encoderShouldEmitUTF8Identifier: false),
                StandardOutputEncoding = Encoding.UTF8,
                StandardErrorEncoding = Encoding.UTF8
            };
            startInfo.ArgumentList.Add("-Dfile.encoding=UTF-8");
            startInfo.ArgumentList.Add("-jar");
            startInfo.ArgumentList.Add(_jarPath);

            _javaProcess = new Process { StartInfo = startInfo };
            bool initialized = false;
            try
            {
                if (!_javaProcess.Start())
                    throw new InvalidOperationException("Failed to start the Java process.");

                _javaProcess.OutputDataReceived += (_, e) =>
                {
                    if (e.Data != null)
                        Debug.WriteLine(e.Data);
                };
                _javaProcess.BeginOutputReadLine();

                IReadOnlyList<string> response = ExecuteCommandLocked("formato maquina");
                if (!response.Contains(
                        "Formato de salida establecido a: maquina",
                        StringComparer.Ordinal))
                {
                    throw new InvalidOperationException(
                        $"Java did not accept the startup command 'formato maquina'.{Environment.NewLine}{string.Join(Environment.NewLine, response)}");
                }

                _machineFormat = true;
                initialized = true;
            }
            catch (Exception ex) when (IsCommunicationError(ex))
            {
                throw new InvalidOperationException(
                    "Failed to initialize the Java process. Ensure Java is installed and the bundled JAR is current.",
                    ex);
            }
            finally
            {
                if (!initialized)
                    DisposeProcessLocked();
            }
        }

        private void SetMachineFormatLocked()
        {
            IReadOnlyList<string> response = ExecuteCommandLocked("formato maquina");
            if (!response.Contains(
                    "Formato de salida establecido a: maquina",
                    StringComparer.Ordinal))
            {
                throw new InvalidOperationException(
                    $"Unable to set Java output to machine format before listing.{Environment.NewLine}{string.Join(Environment.NewLine, response)}");
            }

            _machineFormat = true;
        }

        private IReadOnlyList<string> ExecuteCommandLocked(string command)
        {
            Process process = _javaProcess
                ?? throw new InvalidOperationException("The Java process is not running.");
            if (process.HasExited)
                throw new InvalidOperationException("The Java process is not running.");

            process.StandardInput.WriteLine(command);
            process.StandardInput.Flush();

            List<string> output = [];
            while (true)
            {
                string? line;
                try
                {
                    line = process.StandardError.ReadLineAsync()
                        .WaitAsync(CommandTimeout)
                        .GetAwaiter()
                        .GetResult();
                }
                catch (TimeoutException)
                {
                    if (!process.HasExited)
                    {
                        process.Kill(entireProcessTree: true);
                        process.WaitForExit();
                    }

                    DisposeProcessLocked();
                    throw new TimeoutException($"Java did not complete '{command}' within {CommandTimeout}.");
                }

                if (line == null)
                {
                    throw new IOException(
                        $"Java process ended before completing '{command}'.{Environment.NewLine}{string.Join(Environment.NewLine, output)}");
                }

                string message = RemoveLoggerPrefix(line);
                if (message.StartsWith("Consola iniciada.", StringComparison.Ordinal))
                    continue;

                if (message == CommandCompleteMarker ||
                    message.StartsWith("Tiempo de ejecución:", StringComparison.Ordinal))
                {
                    return output;
                }

                output.Add(message);
            }
        }

        private bool IsRunningLocked() => _javaProcess != null && !_javaProcess.HasExited;

        private void DisposeProcessLocked()
        {
            if (_javaProcess == null)
                return;

            try
            {
                if (!_javaProcess.HasExited)
                {
                    _javaProcess.Kill(entireProcessTree: true);
                    _javaProcess.WaitForExit();
                }
            }
            catch (Exception ex) when (IsCommunicationError(ex))
            {
                Debug.WriteLine($"Error terminating Java process: {ex}");
            }
            finally
            {
                _javaProcess.Dispose();
                _javaProcess = null;
                _machineFormat = false;
            }
        }

        private static string RemoveLoggerPrefix(string line)
        {
            if (line.Length < 22 ||
                line[4] != '-' ||
                line[7] != '-' ||
                line[10] != ' ' ||
                line[13] != ':' ||
                line[16] != ':' ||
                line[19] != ' ' ||
                line[20] != '[')
            {
                return line;
            }

            int endOfPrefix = line.IndexOf("] ", 20, StringComparison.Ordinal);
            return endOfPrefix < 0 ? line : line[(endOfPrefix + 2)..];
        }

        private static bool IsCommunicationError(Exception exception) =>
            exception is IOException or InvalidOperationException or TimeoutException or System.ComponentModel.Win32Exception;
    }
}
