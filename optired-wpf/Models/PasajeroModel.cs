namespace OptiRed.Models;

public sealed record PasajeroModel(string Nombre, IReadOnlyList<int> Viajes)
{
    internal static PasajeroModel ParseMachineRecord(string record)
    {
        string[] fields = MachineFormatParser.SplitTopLevel(record, ';');
        MachineFormatParser.RequireFieldCount(fields, 2, record);

        int[] viajes = MachineFormatParser
            .ParseList(fields[1])
            .Select(MachineFormatParser.ParseInteger)
            .ToArray();

        return new PasajeroModel(fields[0], viajes);
    }
}
