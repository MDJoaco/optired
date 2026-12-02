using System.Globalization;

namespace OptiRed.Models;

public sealed record ViajeModel(
    int Id,
    PuntoModel Inicio,
    PuntoModel Fin,
    DateTime Timestamp,
    string Motivo,
    string? Tarifa)
{
    internal static ViajeModel ParseMachineRecord(string record)
    {
        string[] fields = record.Split(';');
        if (fields.Length is not (7 or 8))
            throw new FormatException($"Expected 7 or 8 fields, got {fields.Length}: {record}");

        return new ViajeModel(
            MachineFormatParser.ParseInteger(fields[0]),
            PuntoModel.ParseMachineFields(fields[1], fields[2]),
            PuntoModel.ParseMachineFields(fields[3], fields[4]),
            DateTime.Parse(fields[5], CultureInfo.InvariantCulture),
            fields[6],
            fields.Length == 8 ? fields[7] : null
        );
    }
}
