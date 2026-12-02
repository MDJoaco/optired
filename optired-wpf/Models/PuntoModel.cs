namespace OptiRed.Models;

public sealed record PuntoModel(double X, double Y)
{
    internal static PuntoModel ParseMachineFields(string x, string y) =>
        new(MachineFormatParser.ParseNumber(x), MachineFormatParser.ParseNumber(y));

    internal static PuntoModel ParseHumanReadable(string value)
    {
        string coordinates = value.Trim();
        if (coordinates.Length < 5 || coordinates[0] != '(' || coordinates[^1] != ')')
            throw new FormatException($"Invalid destination point: {value}");

        string[] fields = coordinates[1..^1].Split(',', StringSplitOptions.TrimEntries);
        MachineFormatParser.RequireFieldCount(fields, 2, value);
        return ParseMachineFields(fields[0], fields[1]);
    }
}
