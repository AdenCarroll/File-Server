package Aden.FileServer.DTO;

import java.time.Instant;

public record FileInfo(
        String storedName,
        String originalNameGuess,
        long size,
        Instant lastModified
) {}