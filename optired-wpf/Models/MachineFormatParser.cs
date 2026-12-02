using System.Globalization;

namespace OptiRed.Models;

internal static class MachineFormatParser
{
    public static string[] SplitTopLevel(string value, char separator)
    {
        List<string> parts = [];
        int depth = 0;
        int start = 0;

        for (int i = 0; i < value.Length; i++)
        {
            if (value[i] == '[')
                depth++;
            else if (value[i] == ']')
            {
                depth--;
                if (depth < 0)
                    throw new FormatException($"Unbalanced machine-format record: {value}");
            }
            else if (value[i] == separator && depth == 0)
            {
                parts.Add(value[start..i]);
                start = i + 1;
            }
        }

        if (depth != 0)
            throw new FormatException($"Unbalanced machine-format record: {value}");

        parts.Add(value[start..]);
        return parts.ToArray();
    }

    public static string[] ParseList(string value)
    {
        if (value.Length < 2 || value[0] != '[' || value[^1] != ']')
            throw new FormatException($"Expected a bracketed list, got: {value}");

        string content = value[1..^1];
        return content.Length == 0 ? [] : SplitTopLevel(content, ',');
    }

    public static double ParseNumber(string value)
    {
        if (double.TryParse(value, NumberStyles.Float, CultureInfo.InvariantCulture, out double result))
            return result;

        throw new FormatException($"Invalid number in machine-format record: {value}");
    }

    public static int ParseInteger(string value)
    {
        if (int.TryParse(value, NumberStyles.Integer, CultureInfo.InvariantCulture, out int result))
            return result;

        throw new FormatException($"Invalid integer in machine-format record: {value}");
    }

    public static void RequireFieldCount(string[] fields, int expected, string record)
    {
        if (fields.Length != expected)
            throw new FormatException($"Expected {expected} fields, got {fields.Length}: {record}");
    }
}
