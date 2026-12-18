package com.example.demo.patterns.command;

import java.time.LocalDateTime;

// GoF Command - gecmis kaydi: frontend'e donen islem gunlugu satiri.
public record CommandHistoryEntry(String action, String fromStatus, String toStatus,
                                  boolean undoable, LocalDateTime at) { }
