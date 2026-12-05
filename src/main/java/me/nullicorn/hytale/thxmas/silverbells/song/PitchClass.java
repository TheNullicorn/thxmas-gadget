package me.nullicorn.hytale.thxmas.silverbells.song;

public enum PitchClass {
    C,
    CSharp,
    D,
    DSharp,
    E,
    F,
    FSharp,
    G,
    GSharp,
    A,
    ASharp,
    B;

    private static final PitchClass[] VALUES = values();
    public static final int COUNT = VALUES.length;

    public static PitchClass fromMidi(final int midiValue) {
        return VALUES[midiValue % COUNT];
    }
}
