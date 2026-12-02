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
            Loaded += (_, _) => _generatorRutas.Start();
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
            string outputFile = Path.Combine(Path.GetDirectoryName(_project.FilePath)!, "trips.csv");
            DateTimeOffset now = DateTimeOffset.UtcNow;

            btnGenerarDatos.IsEnabled = false;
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
            
            lblPasajeros.Content = $"{quantity} pasajeros";

            _project.SetProperty("TRIPS", "trips.csv");
        }

        private void btnGenerarRutas_Click(object sender, RoutedEventArgs e)
        {
            _generatorRutas.CargarViajes(_project.GetValue("TRIPS"));
            _generatorRutas.CargarMapa(_project.GetValue("MAP"));
            _generatorRutas.GenerarRutas(_project.GetValue("ALGORITHM"));
            callesMapa.Segmentos = new List<SegmentoModel>();
            recorridosMapa.Segmentos = new List<SegmentoModel>();
            var recorridos = _generatorRutas.ListarRecorridos();
            var calles = _generatorRutas.ListarCalles();
            
            foreach ( var calle in calles )
            {
                callesMapa.Segmentos.Concat(calle.Segmentos);
            }

            foreach (var recorrido in recorridos)
            {
                recorridosMapa.Segmentos.Concat(recorrido.Segmentos);
            }
        }

    }
}
