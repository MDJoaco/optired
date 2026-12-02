using System.Diagnostics;
using System.IO;
using System.Windows;

namespace OptiRed.Integration
{
    internal class GeneradorDatos
    {
        private string _contenidos;
        private string _ejecutable;

        public GeneradorDatos(string contenidos, string ejecutable)
        {
            _contenidos = contenidos;
            _ejecutable = ejecutable;
        }

        public void Generate() // TODO: Arguments
        {
            try
            {
                string path = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, _contenidos, _ejecutable);
                ProcessStartInfo startInfo = new ProcessStartInfo
                {
                    FileName = path,
                    Arguments = $"", // Add any necessary arguments here
                    UseShellExecute = true,
                    CreateNoWindow = true,
                    RedirectStandardOutput = true,
                    RedirectStandardError = true,
                    WindowStyle = ProcessWindowStyle.Hidden
                };

                Process? process = Process.Start(startInfo);

                if (process == null)
                {
                    MessageBox.Show("Failed to start the process.");
                    return;
                }

                // TODO: Main logic.

                process.Close();
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Failed to launch process: {ex.Message}");
            }
        }
    }
}
