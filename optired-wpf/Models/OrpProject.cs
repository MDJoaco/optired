using System.Collections.ObjectModel;
using System.IO;

namespace OptiRed.Models
{
    public sealed class OrpProject
    {
        private readonly object _sync = new();
        private readonly Dictionary<string, string> _properties = new(StringComparer.OrdinalIgnoreCase);

        public OrpProject(string filePath)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(filePath);
            FilePath = Path.GetFullPath(filePath);

            if (!File.Exists(FilePath))
                throw new FileNotFoundException("The ORP project file was not found.", FilePath);

            string[] lines = File.ReadAllLines(FilePath);
            if (lines.Length % 2 != 0)
                throw new InvalidDataException("The ORP project file must contain alternating property names and values.");

            for (int i = 0; i < lines.Length; i += 2)
            {
                if (!_properties.TryAdd(lines[i], lines[i + 1]))
                    throw new InvalidDataException($"The ORP project contains the duplicate property '{lines[i]}'.");
            }
        }

        public string FilePath { get; }
        public string ParentDirectory => Path.GetDirectoryName(FilePath) ?? string.Empty;

        public IReadOnlyDictionary<string, string> Properties
        {
            get
            {
                lock (_sync)
                    return new ReadOnlyDictionary<string, string>(new Dictionary<string, string>(_properties, StringComparer.OrdinalIgnoreCase));
            }
        }

        public string? GetValue(string property)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(property);
            lock (_sync)
                return _properties.TryGetValue(property, out string? value) ? value : null;
        }

        public string? GetPathValue(string property)
        {
            string? value = GetValue(property);
            if (value is null)
                return null;
            return Path.Combine(ParentDirectory, value);
        }

        public void AddProperty(string property, string value)
        {
            ValidateProperty(property, value);
            lock (_sync)
            {
                if (!_properties.TryAdd(property, value))
                    throw new InvalidOperationException($"The ORP project already contains the property '{property}'.");

                Save();
            }
        }

        public bool RemoveProperty(string property)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(property);
            lock (_sync)
            {
                if (!_properties.Remove(property))
                    return false;

                Save();
                return true;
            }
        }

        public void ModifyProperty(string property, string value)
        {
            ValidateProperty(property, value);
            lock (_sync)
            {
                if (!_properties.ContainsKey(property))
                    throw new KeyNotFoundException($"The ORP project does not contain the property '{property}'.");

                _properties[property] = value;
                Save();
            }
        }

        public bool ContainsProperty(string property)
        {
            return _properties.ContainsKey(property);
        }

        public void SetProperty(string property, string value)
        {
            ValidateProperty(property, value);
            lock (_sync)
            {
                bool hadPreviousValue = _properties.TryGetValue(property, out string? previousValue);
                _properties[property] = value;
                try
                {
                    Save();
                }
                catch
                {
                    if (hadPreviousValue)
                        _properties[property] = previousValue!;
                    else
                        _properties.Remove(property);

                    throw;
                }
            }
        }

        private void Save()
        {
            List<string> lines = new(_properties.Count * 2);
            foreach ((string property, string value) in _properties)
            {
                lines.Add(property);
                lines.Add(value);
            }

            File.WriteAllLines(FilePath, lines);
        }

        private static void ValidateProperty(string property, string value)
        {
            ArgumentException.ThrowIfNullOrWhiteSpace(property);
            ArgumentNullException.ThrowIfNull(value);
            if (property.Contains('\r') || property.Contains('\n') || value.Contains('\r') || value.Contains('\n'))
                throw new ArgumentException("ORP property names and values cannot contain line breaks.");
        }
    }
}
