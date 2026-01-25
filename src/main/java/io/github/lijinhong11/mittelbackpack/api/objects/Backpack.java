package io.github.lijinhong11.mittelbackpack.api.objects;

import io.github.lijinhong11.mdatabase.serialization.annotations.Column;
import io.github.lijinhong11.mdatabase.serialization.annotations.Table;

import java.util.UUID;

@Table(name = "backpacks")
public class Backpack {
    @Column
    private UUID uuid;

    @Column
    private BackpackContents contents;

    public Backpack() {}

    public Backpack(UUID uuid, BackpackContents contents) {
        this.uuid = uuid;
        this.contents = contents;
    }

    public UUID getUUID() {
        return uuid;
    }

    public BackpackContents getContents() {
        return contents;
    }

    public void setContents(BackpackContents contents) {
        this.contents = contents;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }
}
