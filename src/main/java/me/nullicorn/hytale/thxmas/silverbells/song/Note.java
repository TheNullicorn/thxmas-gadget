package me.nullicorn.hytale.thxmas.silverbells.song;

/// Identifies a musical note by its pitch class and octave.
public record Note(PitchClass pitchClass, int octave) implements Comparable<Note> {
    public Note {
        if (octave < -1) {
            throw new IllegalArgumentException("octave must be at least -1, but got " + octave);
        }
        if (octave >= 10) {
            throw new IllegalArgumentException("octave must be less than 10, but got " + octave);
        }
    }

    public static Note fromMidi(final int midiValue) {
        if (midiValue < 0) {
            throw new IllegalArgumentException("midiValue must be at least 0, but got " + midiValue);
        }
        if (midiValue >= 128) {
            throw new IllegalArgumentException("midiValue must be less than 128, but got " + midiValue);
        }
        return new Note(PitchClass.fromMidi(midiValue), midiValue / PitchClass.COUNT - 1);
    }

    @Override
    public int compareTo(final Note o) {
        // Compare by octave first, then by pitch class (for notes in the same octave).
        final int result = Integer.compare(this.octave, o.octave);
        return result == 0
            ? this.pitchClass.compareTo(o.pitchClass)
            : result;
    }
}
