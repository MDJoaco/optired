using System.Diagnostics;
using System.Globalization;
using System.IO;

namespace OptiRed.Integration
{
    internal sealed class GeneradorDatos
    {
        private readonly string _executablePath;

        public GeneradorDatos(string contenidos, string ejecutable)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(contenidos);
            ArgumentException.ThrowIfNullOrWhiteSpace(ejecutable);
            _executablePath = Path.Combine(AppDomain.CurrentDomain.BaseDirectory, contenidos, ejecutable);
        }

        public async Task GenerateTripsAsync(
            int quantity,
            string outputFile,
            string namesFile,
            string surnamesFile,
            double rangeInitial,
            double rangeFinal,
            int rangePrecision,
            DateTimeOffset timeInitial,
            DateTimeOffset timeFinal)
        {
            if (quantity <= 0)
                throw new ArgumentOutOfRangeException(nameof(quantity), "Quantity must be greater than zero.");
            ArgumentException.ThrowIfNullOrWhiteSpace(outputFile);
            ArgumentException.ThrowIfNullOrWhiteSpace(namesFile);
            ArgumentException.ThrowIfNullOrWhiteSpace(surnamesFile);
            if (!double.IsFinite(rangeInitial) || !double.IsFinite(rangeFinal) || rangeInitial >= rangeFinal)
                throw new ArgumentOutOfRangeException(nameof(rangeFinal), "The coordinate range must be finite and increasing.");
            if (rangePrecision < 0 || rangePrecision > 9)
                throw new ArgumentOutOfRangeException(nameof(rangePrecision), "Precision must be between 0 and 9 decimal places.");
            if (timeInitial >= timeFinal)
                throw new ArgumentException("The initial time must be earlier than the final time.");
            if (!File.Exists(namesFile))
                throw new FileNotFoundException("The names list was not found.", namesFile);
            if (!File.Exists(surnamesFile))
                throw new FileNotFoundException("The surnames list was not found.", surnamesFile);
            if (!File.Exists(_executablePath))
                throw new FileNotFoundException("The native data generator was not found. Build it for Windows and place it in the configured Executables folder.", _executablePath);

            string fullOutputPath = Path.GetFullPath(outputFile);
            string? outputDirectory = Path.GetDirectoryName(fullOutputPath);
            if (outputDirectory is not null)
                Directory.CreateDirectory(outputDirectory);

            ProcessStartInfo startInfo = new()
            {
                FileName = _executablePath,
                UseShellExecute = false,
                CreateNoWindow = true,
                RedirectStandardOutput = true,
                RedirectStandardError = true,
                WorkingDirectory = Path.GetDirectoryName(_executablePath)!
            };
            startInfo.ArgumentList.Add("trips");
            startInfo.ArgumentList.Add(fullOutputPath);
            startInfo.ArgumentList.Add(quantity.ToString(CultureInfo.InvariantCulture));
            startInfo.ArgumentList.Add(Path.GetFullPath(namesFile));
            startInfo.ArgumentList.Add(Path.GetFullPath(surnamesFile));
            startInfo.ArgumentList.Add(rangeInitial.ToString(CultureInfo.InvariantCulture));
            startInfo.ArgumentList.Add(rangeFinal.ToString(CultureInfo.InvariantCulture));
            startInfo.ArgumentList.Add(rangePrecision.ToString(CultureInfo.InvariantCulture));
            startInfo.ArgumentList.Add(timeInitial.ToUnixTimeSeconds().ToString(CultureInfo.InvariantCulture));
            startInfo.ArgumentList.Add(timeFinal.ToUnixTimeSeconds().ToString(CultureInfo.InvariantCulture));

            using Process process = new() { StartInfo = startInfo };
            if (!process.Start())
                throw new InvalidOperationException("Failed to start the native data generator.");

            Task<string> standardOutput = process.StandardOutput.ReadToEndAsync();
            Task<string> standardError = process.StandardError.ReadToEndAsync();
            await process.WaitForExitAsync();

            string error = await standardError;
            string output = await standardOutput;
            if (process.ExitCode != 0)
            {
                throw new InvalidOperationException(
                    $"The data generator exited with code {process.ExitCode}.{Environment.NewLine}{error}{output}".Trim());
            }
        }
    }
}
