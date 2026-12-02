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
            _generatorRutas.Start();

            LoadORPData();
        }

        private bool LoadORPData()
        {
            if (!_project.ContainsProperty("TRIPS") || !_project.ContainsProperty("MAP"))
            {
                MessageBox.Show(this, "The ORP project file is missing required properties, add them in the configuration window.");
                return false;
            }

            bool allowed = true;

            if (!_project.ContainsProperty("TRIPS"))
            {
                MessageBox.Show(this, "No trips have been defined in the project, you can generate some in the main project window.");
                allowed = false;
            } else
            {
                _generatorRutas.CargarViajes(_project.GetPathValue("TRIPS"));

                var viajes = _generatorRutas.ListarViajes();
                var pasajeros = _generatorRutas.ListarPasajeros();

                lblPasajeros.Content = $"{pasajeros.Count} pasajeros, {viajes.Count} viajes";
            }

            if (!_project.ContainsProperty("MAP"))
            {
                MessageBox.Show(this, "No map has been defined in the project, you can define one in the configuration window.");
                allowed = false;
            }
            else
            {
                _generatorRutas.CargarMapa(_project.GetPathValue("MAP"));

                List<SegmentoModel> segmentosCalles = [];
                var calles = _generatorRutas.ListarCalles();

                foreach (var calle in calles)
                {
                    segmentosCalles.AddRange(calle.Segmentos);
                }

                callesMapa.Segmentos = segmentosCalles;
            }

            return allowed;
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
                LoadORPData();
            };
            _configWindow.ShowDialog();
        }

        private void btnMapa_Click(object sender, RoutedEventArgs e)
        {
            new MapWindow(callesMapa, recorridosMapa).ShowDialog();
        }

        private void btnEstadisticas_Click(object sender, RoutedEventArgs e)
        {
            if (!LoadORPData())
            {
                return;
            }

            var calles = _generatorRutas.ListarCalles();
            var pasajeros = _generatorRutas.ListarPasajeros();
            var recorridos = _generatorRutas.ListarRecorridos();
            var viajes = _generatorRutas.ListarViajes();

            string totalCalles = $"{calles.Count()} calles";
            string totalPasajeros = $"{pasajeros.Count()} pasajeros";
            string totalRecorridos = $"{recorridos.Count()} recorridos";
            string totalViajes = $"{viajes.Count()} viajes";
            //string totalDistancia = $"{_generatorRutas.ListarCalles().}";
            string pasajerosRecorrido = $"{pasajeros.Count() / recorridos.Count()}";

            new StatsWindow(totalCalles, totalPasajeros, totalRecorridos, totalViajes, pasajerosRecorrido).ShowDialog();

            
            //new StatsWindow()
        }

        private async void btnGenerarDatos_Click(object sender, RoutedEventArgs e)
        {
            if (!int.TryParse(txtDataGen.Text, NumberStyles.Integer, CultureInfo.InvariantCulture, out int quantity) || quantity <= 0)
            {
                MessageBox.Show(this, "Enter a quantity greater than zero.", "Invalid quantity", MessageBoxButton.OK, MessageBoxImage.Warning);
                return;
            }

            string executableDirectory = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, "Executables", "optired-data", "assets");
            string outputFile = Path.Combine(_project.ParentDirectory, $"trips.csv");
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

            LoadORPData();
        }

        private async void btnGenerarRutas_Click(object sender, RoutedEventArgs e)
        {
            if (!LoadORPData())
                return;

            btnGenerarRutas.IsEnabled = false;
            try
            {
                string prioridad = _project.GetValue("ALGORITHM") ?? "normal";

                if (_generatorRutas.GenerarRutas(prioridad) != 0)
                {
                    MessageBox.Show(this, "Unable to generate routes with Java.", "Route generation failed", MessageBoxButton.OK, MessageBoxImage.Error);
                    return;
                }

                List<SegmentoModel> segmentosRutas = [];
                var rutas = _generatorRutas.ListarRecorridos();

                foreach (var ruta in rutas)
                {
                    segmentosRutas.AddRange(ruta.Segmentos);
                }

                recorridosMapa.Segmentos = segmentosRutas;

                lblRecorridosShow.Content = $"{rutas.Count} recorridos generados.";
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
