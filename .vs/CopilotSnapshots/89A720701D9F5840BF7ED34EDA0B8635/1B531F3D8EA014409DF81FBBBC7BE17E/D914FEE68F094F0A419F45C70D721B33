using OptiRed.Integration;
using OptiRed.Models;
using OptiRed.Windows;
using System.Globalization;
using System.IO;
using System.Windows;

namespace OptiRed
{
    /// <summary>
    /// Interaction logic for MainWindow.xaml
    /// </summary>
    public partial class MainWindow : Window
    {
        private readonly OrpProject _project;
        private readonly GeneradorRutas _generatorRutas;
        private readonly GeneradorDatos _generadorDatos;
        private ConfigWindow? _configWindow;

        public MainWindow(string projectFilePath)
        {
            InitializeComponent();
            _project = new OrpProject(projectFilePath);
            _generatorRutas = new GeneradorRutas("Executables", "optired-rutas.jar");
            _generadorDatos = new GeneradorDatos("Executables", "optired-datos.exe");
        }

        private async void Window_Loaded(object sender, RoutedEventArgs e)
        {
            lblPasajeros.Content = "Loading project data...";
            await LoadFromORPAsync();
        }

        private Task<bool>? _loadFromORPTask;

        private Task<bool> LoadFromORPAsync()
        {
            if (_loadFromORPTask is { IsCompleted: false })
                return _loadFromORPTask;

            return _loadFromORPTask = LoadFromORPCoreAsync();
        }

        private async Task<bool> LoadFromORPCoreAsync()
        {
            btnConfiguracion.IsEnabled = false;
            try
            {
                if (!_project.ContainsProperty("TRIPS") || !_project.ContainsProperty("MAP"))
                {
                    MessageBox.Show(this, "The ORP project does not contain the required properties for trips and map.", "Missing properties", MessageBoxButton.OK, MessageBoxImage.Warning);
                    return false;
                }

                string? tripsPath = _project.GetPathValue("TRIPS");
                string? mapPath = _project.GetPathValue("MAP");
                try
                {
                    (int pasajeros, int viajes) = await Task.Run(() =>
                    {
                        if (_generatorRutas.CargarViajes(tripsPath!) != 0 ||
                            _generatorRutas.CargarMapa(mapPath!) != 0)
                            return (-1, -1);

                        return (_generatorRutas.ListarPasajeros().Count, _generatorRutas.ListarViajes().Count);
                    });

                    if (pasajeros < 0)
                        return false;

                    lblPasajeros.Content = $"{pasajeros} pasajeros, {viajes} viajes";
                    return true;
                }
                catch (Exception ex) when (ex is IOException or InvalidOperationException or FormatException or ArgumentException or TimeoutException)
                {
                    MessageBox.Show(this, $"Unable to load project data from Java:{Environment.NewLine}{ex.Message}", "Java communication failed", MessageBoxButton.OK, MessageBoxImage.Error);
                    return false;
                }
            }
            finally
            {
                btnConfiguracion.IsEnabled = true;
            }
        }

        protected override void OnClosed(EventArgs e)
        {
            _generatorRutas.Stop();
            base.OnClosed(e);
        }

        private void btnConfiguracion_Click(object sender, RoutedEventArgs e)
        {
            if (_configWindow != null && _configWindow.IsVisible)
            {
                _configWindow.Activate();
                return;
            }

            _configWindow = new ConfigWindow(_project);
            _configWindow.Closed += async (_, _) =>
            {
                _configWindow = null;
                await LoadFromORPAsync();
            };
            _configWindow.ShowDialog();
        }

        private void btnMapa_Click(object sender, RoutedEventArgs e)
        {
        }

        private void btnEstadisticas_Click(object sender, RoutedEventArgs e)
        {
        }

        private async void btnGenerarDatos_Click(object sender, RoutedEventArgs e)
        {
            if (!int.TryParse(txtDataGen.Text, NumberStyles.Integer, CultureInfo.InvariantCulture, out int quantity) || quantity <= 0)
            {
                MessageBox.Show(this, "Enter a quantity greater than zero.", "Invalid quantity", MessageBoxButton.OK, MessageBoxImage.Warning);
                return;
            }

            string executableDirectory = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "Executables", "optired-data", "assets");
            string outputFile = Path.Combine(_project.ParentDirectory, $"trips-{Guid.NewGuid():N}.csv");
            DateTimeOffset now = DateTimeOffset.UtcNow;

            btnGenerarDatos.IsEnabled = false;
            bool generated = false;
            try
            {
                await _generadorDatos.GenerateTripsAsync(
                    quantity,
                    outputFile,
                    Path.Combine(executableDirectory, "names.txt"),
                    Path.Combine(executableDirectory, "surnames.txt"),
                    0,
                    1000,
                    3,
                    now,
                    now.AddDays(1));

                generated = true;
                MessageBox.Show(this, $"Generated {quantity} trips at:{Environment.NewLine}{outputFile}", "Generation complete", MessageBoxButton.OK, MessageBoxImage.Information);
            }
            catch (Exception ex) when (ex is IOException or InvalidOperationException or System.ComponentModel.Win32Exception or UnauthorizedAccessException)
            {
                MessageBox.Show(this, $"Unable to generate trips:{Environment.NewLine}{ex.Message}", "Generation failed", MessageBoxButton.OK, MessageBoxImage.Error);
            }
            finally
            {
                btnGenerarDatos.IsEnabled = true;
            }

            if (!generated)
                return;

            try
            {
                _project.SetProperty("TRIPS", Path.GetFileName(outputFile));
            }
            catch (Exception ex) when (ex is IOException or UnauthorizedAccessException)
            {
                MessageBox.Show(this, $"Unable to update the project with the generated trips file:{Environment.NewLine}{ex.Message}", "Project update failed", MessageBoxButton.OK, MessageBoxImage.Error);
                return;
            }

            await LoadFromORPAsync();
        }

        private async void btnGenerarRutas_Click(object sender, RoutedEventArgs e)
        {
            if (!await LoadFromORPAsync())
                return;

            btnGenerarRutas.IsEnabled = false;
            try
            {
                string prioridad = _project.GetValue("ALGORITHM") ?? "normal";
                var segments = await Task.Run(() =>
                {
                    List<SegmentoModel> segmentosCalles = [];
                    List<SegmentoModel> segmentosRecorridos = [];
                    if (_generatorRutas.GenerarRutas(prioridad) != 0)
                        return (false, segmentosCalles, segmentosRecorridos);

                    foreach (var calle in _generatorRutas.ListarCalles())
                        segmentosCalles.AddRange(calle.Segmentos);
                    foreach (var recorrido in _generatorRutas.ListarRecorridos())
                        segmentosRecorridos.AddRange(recorrido.Segmentos);

                    return (true, segmentosCalles, segmentosRecorridos);
                });

                if (segments.Item1)
                {
                    callesMapa.Segmentos = segments.segmentosCalles;
                    recorridosMapa.Segmentos = segments.segmentosRecorridos;
                }
            }
            catch (Exception ex) when (ex is IOException or InvalidOperationException or FormatException or ArgumentException or TimeoutException)
            {
                MessageBox.Show(this, $"Unable to generate routes with Java:{Environment.NewLine}{ex.Message}", "Route generation failed", MessageBoxButton.OK, MessageBoxImage.Error);
            }
            finally
            {
                btnGenerarRutas.IsEnabled = true;
            }
        }

    }
}
