package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// GoF Command - Invoker: komutlari calistirir, randevu bazinda gecmis yigini tutar ve
// son islemi geri alir. Invoker, komutun ne yaptigini bilmez; yalnizca execute/undo cagirir.
@Service
public class AppointmentCommandInvoker {
    private static final int MAX_HISTORY_PER_APPOINTMENT = 20;

    private final Map<Long, Deque<AppointmentCommand>> undoStacks = new ConcurrentHashMap<>();
    private final Map<Long, List<CommandHistoryEntry>> logs = new ConcurrentHashMap<>();

    public Appointment run(AppointmentCommand command) {
        Deque<AppointmentCommand> stack = undoStacks.computeIfAbsent(command.appointmentId(), k -> new ArrayDeque<>());
        synchronized (stack) {
            Appointment result = command.execute();
            stack.push(command);
            while (stack.size() > MAX_HISTORY_PER_APPOINTMENT) stack.removeLast();
            log(command.appointmentId(), new CommandHistoryEntry(command.name(),
                    command.previousStatus(),
                    command.resultStatus(), command.isUndoable(), LocalDateTime.now()));
            return result;
        }
    }

    public Appointment undoLast(Long appointmentId, String currentStatus) {
        Deque<AppointmentCommand> stack = undoStacks.get(appointmentId);
        if (stack == null) throw new IllegalStateException("Geri alinacak islem yok.");
        synchronized (stack) {
            AppointmentCommand last = stack.peek();
            if (last == null) throw new IllegalStateException("Geri alinacak islem yok.");
            if (!last.isUndoable()) throw new IllegalStateException("Son islem geri alinamaz: " + last.name());
            if (currentStatus != null && !currentStatus.equalsIgnoreCase(last.resultStatus())) {
                throw new IllegalStateException("Randevu bu arada degisti; son islem geri alinamaz.");
            }
            Appointment result = last.undo();
            stack.pop();
            log(appointmentId, new CommandHistoryEntry("Geri alındı: " + last.name(),
                    last.resultStatus(), result.getStatus(), false, LocalDateTime.now()));
            return result;
        }
    }

    public List<CommandHistoryEntry> history(Long appointmentId) {
        List<CommandHistoryEntry> entries = logs.get(appointmentId);
        if (entries == null) return List.of();
        synchronized (entries) { return List.copyOf(entries); }
    }

    public boolean canUndo(Long appointmentId) {
        Deque<AppointmentCommand> stack = undoStacks.get(appointmentId);
        if (stack == null) return false;
        synchronized (stack) {
            AppointmentCommand last = stack.peek();
            return last != null && last.isUndoable();
        }
    }

    /** Randevu silindiginde bellekteki gecmisi de temizler. */
    public void forget(Long appointmentId) {
        undoStacks.remove(appointmentId);
        logs.remove(appointmentId);
    }

    private void log(Long id, CommandHistoryEntry entry) {
        List<CommandHistoryEntry> entries = logs.computeIfAbsent(id, k -> Collections.synchronizedList(new ArrayList<>()));
        entries.add(entry);
    }
}
