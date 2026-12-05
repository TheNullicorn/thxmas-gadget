package me.nullicorn.hytale.thxmas.silverbells.asset.song;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import me.nullicorn.hytale.thxmas.silverbells.song.Note;

import javax.sound.midi.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MidiSongAsset extends SongAsset {
    public static final BuilderCodec<MidiSongAsset> CODEC = BuilderCodec.builder(
            MidiSongAsset.class,
            MidiSongAsset::new,
            SongAsset.ABSTRACT_CODEC)
        .appendInherited(
            new KeyedCodec<>("Title", Codec.STRING, true),
            (asset, value) -> asset.title = value,
            (asset) -> asset.title,
            (asset, parent) -> asset.title = parent.title
        ).add()
        .appendInherited(
            new KeyedCodec<>("MidiFile", Codec.STRING, true),
            (asset, value) -> asset.midiFilePath = value,
            (asset) -> asset.midiFilePath,
            (asset, parent) -> asset.midiFilePath = parent.midiFilePath
        ).addValidator(Validators.nonNull()).add()
        .build();

    private String title;
    private String midiFilePath;
    private final List<Note> notes = new ArrayList<>();

    public String getMidiFilePath() {
        return this.midiFilePath;
    }

    @Override
    public String getTitle() {
        return this.title;
    }

    @Override
    public Iterator<Note> getNotes() {
        return this.notes.iterator();
    }

    public void load(final Sequence sequence) {
        this.notes.clear();

        final Track track = sequence.getTracks()[1];
        for (int i = 0; i < track.size(); i++) {
            final MidiEvent event = track.get(i);
            final MidiMessage message = event.getMessage();
            if (message instanceof final ShortMessage shortMessage) {
                final int command = shortMessage.getCommand();
                if (command == ShortMessage.NOTE_ON) {
                    final int noteNumber = shortMessage.getData1();
                    final int noteVelocity = shortMessage.getData2();

                    // NOTE_ON with velocity=0 counts as a NOTE_OFF.
                    if (noteVelocity == 0) {
                        continue;
                    }

                    final Note note = Note.fromMidi(noteNumber);
                    this.notes.add(note);
                }
            }
        }
    }
}
