namespace OptiRed.Models;

public sealed record SegmentoModel(int Id, PuntoModel Inicio, PuntoModel Fin, PuntoModel Bezier)
{
    internal static SegmentoModel ParseMachineRecord(string record)
    {
        string[] fields = record.Split(';');
        MachineFormatParser.RequireFieldCount(fields, 7, record);

        return new SegmentoModel(
            MachineFormatParser.ParseInteger(fields[0]),
            PuntoModel.ParseMachineFields(fields[1], fields[2]),
            PuntoModel.ParseMachineFields(fields[3], fields[4]),
            PuntoModel.ParseMachineFields(fields[5], fields[6])
        );
    }
}
