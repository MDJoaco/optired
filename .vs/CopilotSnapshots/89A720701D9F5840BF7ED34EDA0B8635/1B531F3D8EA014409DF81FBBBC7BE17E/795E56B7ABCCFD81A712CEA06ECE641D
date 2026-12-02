using Microsoft.Win32;
using OptiRed.Models;
using System.IO;
using System.Windows;
using System.Windows.Controls;

namespace OptiRed.Windows
{
    /// <summary>
    /// Interaction logic for ConfigWindow.xaml
    /// </summary>
    public partial class ConfigWindow : Window
    {
        private readonly OrpProject _project;
        private bool _loading;

        public ConfigWindow(OrpProject project)
        {
            ArgumentNullException.ThrowIfNull(project);
            _loading = true;
            InitializeComponent();
            _project = project;

            txtNombre.Text = _project.GetValue("PROJECT NAME") ?? string.Empty;
            txtAutor.Text = _project.GetValue("AUTHOR") ?? string.Empty;

            LoadSetting(cbAlgoritmoRutas, "ALGORITHM");
            LoadSetting(cbFiltroDias, "FILTER_DAY");
            LoadSetting(cbFiltroHoras, "FILTER_HOUR");
            LoadSetting(cbConexionMetro, "METRO_CONNECTION");
            LoadSetting(cbParaderosAltaDemanda, "HIGH_DEMAND_STOPS");
            LoadSetting(cbParaderosBajaDemanda, "LOW_DEMAND_STOPS");
            LoadSetting(cbParaderosEstudiantiles, "STUDENT_STOPS");
            LoadSetting(cbZonasComerciales, "COMMERCIAL_ZONES");
            LoadSetting(cbZonasSalud, "HEALTH_ZONES");
            LoadSetting(cbZonasEstudiantes, "STUDENT_ZONES");
            _loading = false;

            BindSetting(cbAlgoritmoRutas, "ALGORITHM");
            BindSetting(cbFiltroDias, "FILTER_DAY");
            BindSetting(cbFiltroHoras, "FILTER_HOUR");
            BindSetting(cbConexionMetro, "METRO_CONNECTION");
            BindSetting(cbParaderosAltaDemanda, "HIGH_DEMAND_STOPS");
            BindSetting(cbParaderosBajaDemanda, "LOW_DEMAND_STOPS");
            BindSetting(cbParaderosEstudiantiles, "STUDENT_STOPS");
            BindSetting(cbZonasComerciales, "COMMERCIAL_ZONES");
            BindSetting(cbZonasSalud, "HEALTH_ZONES");
            BindSetting(cbZonasEstudiantes, "STUDENT_ZONES");
        }

        private void LoadSetting(ComboBox comboBox, string property)
        {
            string? value = _project.GetValue(property);
            if (value == null)
                return;

            foreach (ComboBoxItem item in comboBox.Items)
            {
                string itemValue = item.Tag?.ToString() ?? item.Content?.ToString() ?? string.Empty;
                if (string.Equals(itemValue, value, StringComparison.OrdinalIgnoreCase) ||
                    string.Equals(item.Content?.ToString(), value, StringComparison.OrdinalIgnoreCase))
                {
                    comboBox.SelectedItem = item;
                    return;
                }
            }
        }

        private void BindSetting(ComboBox comboBox, string property)
        {
            comboBox.SelectionChanged += (_, _) =>
            {
                if (_loading || comboBox.SelectedItem is not ComboBoxItem item)
                    return;

                string value = item.Tag?.ToString() ?? item.Content?.ToString() ?? string.Empty;
                try
                {
                    if (_project.GetValue(property) == null)
                        _project.AddProperty(property, value);
                    else
                        _project.ModifyProperty(property, value);
                }
                catch (IOException ex)
                {
                    MessageBox.Show(this, $"Unable to save project settings: {ex.Message}", "OptiRed", MessageBoxButton.OK, MessageBoxImage.Error);
                }
                catch (UnauthorizedAccessException ex)
                {
                    MessageBox.Show(this, $"Unable to save project settings: {ex.Message}", "OptiRed", MessageBoxButton.OK, MessageBoxImage.Error);
                }
            };
        }

        private void btnVolver_Click(object sender, RoutedEventArgs e)
        {
            Close();
        }

        private void btnLoadMapCSV_Click(object sender, RoutedEventArgs e)
        {
            OpenFileDialog openFileDialog = new OpenFileDialog
            {
                Title = "Select the map data file",
                Filter = "CSV files (*.csv)|*.csv",
                InitialDirectory = Environment.GetFolderPath(folder: Environment.SpecialFolder.MyDocuments)
            };

            if (openFileDialog.ShowDialog() == true)
                ImportProjectFile(openFileDialog.FileName, "MAP", "map", ".csv", "map CSV");
        }

        private void btnLoadMapIMG_Click(object sender, RoutedEventArgs e)
        {
            OpenFileDialog openFileDialog = new OpenFileDialog
            {
                Title = "Select the map image file",
                Filter = "Image files|*.png,*.jpg",
                InitialDirectory = Environment.GetFolderPath(folder: Environment.SpecialFolder.MyDocuments)
            };

            if (openFileDialog.ShowDialog() == true)
                ImportProjectFile(openFileDialog.FileName, "IMG", "map", Path.GetExtension(openFileDialog.FileName), "map image");
        }

        private void btnLoadTripsCSV_Click(object sender, RoutedEventArgs e)
        {
            OpenFileDialog openFileDialog = new OpenFileDialog
            {
                Title = "Select the trip data file",
                Filter = "CSV files (*.csv)|*.csv",
                InitialDirectory = Environment.GetFolderPath(folder: Environment.SpecialFolder.MyDocuments)
            };

            if (openFileDialog.ShowDialog() == true)
                ImportProjectFile(openFileDialog.FileName, "TRIPS", "trips", ".csv", "trip CSV");
        }

        private void ImportProjectFile(string sourcePath, string property, string filePrefix, string extension, string description)
        {
            string fileName = $"{filePrefix}-{Guid.NewGuid():N}{extension}";
            string destinationPath = Path.Combine(_project.ParentDirectory, fileName);
            bool copied = false;

            try
            {
                File.Copy(sourcePath, destinationPath);
                copied = true;
                _project.SetProperty(property, fileName);
            }
            catch (Exception ex) when (ex is IOException or UnauthorizedAccessException)
            {
                if (copied)
                {
                    try
                    {
                        File.Delete(destinationPath);
                    }
                    catch (Exception cleanupException) when (cleanupException is IOException or UnauthorizedAccessException)
                    {
                        System.Diagnostics.Debug.WriteLine($"Unable to remove incomplete project import '{destinationPath}': {cleanupException}");
                    }
                }

                MessageBox.Show(this, $"Unable to load {description}:{Environment.NewLine}{ex.Message}", "OptiRed", MessageBoxButton.OK, MessageBoxImage.Error);
            }
        }

        private void txtNombre_TextChanged(object sender, TextChangedEventArgs e)
        {
            if (_loading || sender == null || txtNombre == null || txtNombre.Text == null || _project == null)
                return;

            _project.SetProperty("PROJECT NAME", txtNombre.Text);
        }

        private void txtAutor_TextChanged_1(object sender, TextChangedEventArgs e)
        {
            if (_loading || sender == null || txtAutor == null || txtAutor.Text == null || _project == null)
                return;
            _project.SetProperty("AUTHOR", txtAutor.Text);
        }
    }
}
