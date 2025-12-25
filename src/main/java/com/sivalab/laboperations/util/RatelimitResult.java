package com.sivalab.laboperations.util;

public record RatelimitResult(
        boolean allowed,
        int limit,
        long remaining,
        long restEpochSeconds
)
{

}
