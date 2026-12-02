namespace OptiRed.Models;

public sealed record CalleModel(string Nombre, IReadOnlyList<SegmentoModel> Segmentos)
{
    internal static CalleModel ParseMachineRecord(string record)
    {
        string[] fields = MachineFormatParser.SplitTopLevel(record, ';');
        MachineFormatParser.RequireFieldCount(fields, 2, record);

        SegmentoModel[] segmentos = MachineFormatParser
            .ParseList(fields[1])
            .Select(SegmentoModel.ParseMachineRecord)
            .ToArray();

        return new CalleModel(fields[0], segmentos);
    }
}
