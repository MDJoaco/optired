package me.jdelg.generadorrutas;

public interface Printable {
    String toPrintableString(Format format);

    public enum Format {
        HUMAN_READABLE,
        MACHINE_READABLE
    }
}
