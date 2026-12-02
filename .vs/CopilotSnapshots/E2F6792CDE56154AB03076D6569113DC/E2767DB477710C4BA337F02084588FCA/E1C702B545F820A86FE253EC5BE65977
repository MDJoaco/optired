using OptiRed.Integration;
using System.Windows;

namespace OptiRed
{
    /// <summary>
    /// Interaction logic for MainWindow.xaml
    /// </summary>
    public partial class MainWindow : Window
    {
        private string _projectFilePath;
        private GeneradorRutas _generatorRutas;

        public MainWindow(string projectFilePath)
        {
            InitializeComponent();
            _projectFilePath = projectFilePath;
            _generatorRutas = new GeneradorRutas("Executables", "optired-rutas.jar");
            _generatorRutas.Start();
            Closed += (_, _) => _generatorRutas.Stop();
        }
    }
}
