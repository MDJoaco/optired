namespace OptiRed.Models;

public sealed record RecorridoModel(
    string Nombre,
    PuntoModel Destino,
    IReadOnlyList<SegmentoModel> Segmentos,
    IReadOnlyList<PuntoModel> Paraderos)
{
    internal static RecorridoModel ParseMachineRecord(string record)
    {
        string[] fields = MachineFormatParser.SplitTopLevel(record, ';');
        MachineFormatParser.RequireFieldCount(fields, 4, record);

        SegmentoModel[] segmentos = MachineFormatParser
            .ParseList(fields[2])
            .Select(SegmentoModel.ParseMachineRecord)
            .ToArray();
        PuntoModel[] paraderos = MachineFormatParser
            .ParseList(fields[3])
            .Select(ParseParadero)
            .ToArray();

        return new RecorridoModel(
            fields[0],
            PuntoModel.ParseHumanReadable(fields[1]),
            segmentos,
            paraderos
        );
    }

    private static PuntoModel ParseParadero(string value)
    {
        string[] coordinates = value.Split(';');
        MachineFormatParser.RequireFieldCount(coordinates, 2, value);
        return PuntoModel.ParseMachineFields(coordinates[0], coordinates[1]);
    }
}
