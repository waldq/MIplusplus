package dev.waldq.mipp;

import net.swedz.tesseract.config.annotation.*;

public interface MIPPConfig {
    @ConfigKey
    @ConfigComment("The maximum number of chunks that can be loaded for each player on the server.")
    @Range.Integer(min = 0, max = 100)
    default int maxChunksPerPlayer() {
        return 25;
    }

    @ConfigKey
    @SubSection
    DebugJournal debugJournal();

    interface DebugJournal {
        @ConfigKey
        @ConfigComment("Length of the machine history in buckets.")
        @Range.Integer(min = 1, max = 360)
        default int historyLength() {
            return 60;
        }

        @ConfigKey
        @ConfigComment("Maximum days machines stay bound to a debug journal.")
        @Range.Integer(min = 0, max = 360)
        default int maxLifeSpan() {
            return 30;
        }
    }
}
