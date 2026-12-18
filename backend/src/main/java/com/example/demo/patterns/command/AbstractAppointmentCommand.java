package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import com.example.demo.patterns.facade.AppointmentFacade;

// GoF Command - ortak taban: Receiver (AppointmentFacade) referansini ve geri alma icin
// islem oncesi durum/fiyat goruntusunu (snapshot) tutar.
public abstract class AbstractAppointmentCommand implements AppointmentCommand {
    protected final AppointmentFacade receiver;
    protected final Long appointmentId;
    protected String previousStatus;
    protected Double previousPrice;
    private String resultStatus;
    private boolean executed;

    protected AbstractAppointmentCommand(AppointmentFacade receiver, Long appointmentId) {
        if (appointmentId == null) throw new IllegalArgumentException("Randevu id bos olamaz.");
        this.receiver = receiver;
        this.appointmentId = appointmentId;
    }

    @Override public Long appointmentId() { return appointmentId; }
    @Override public String resultStatus() { return resultStatus; }
    @Override public String previousStatus() { return previousStatus; }
    @Override public boolean isUndoable() { return true; }

    @Override
    public final Appointment execute() {
        if (executed) throw new IllegalStateException("Komut zaten calistirildi: " + name());
        Appointment before = receiver.find(appointmentId);
        previousStatus = before.getStatus() == null ? "pending" : before.getStatus();
        previousPrice = before.getPrice();
        Appointment after = doExecute();
        resultStatus = after.getStatus();
        executed = true;
        return after;
    }

    @Override
    public final Appointment undo() {
        if (!executed) throw new IllegalStateException("Calistirilmamis komut geri alinamaz.");
        if (!isUndoable()) throw new IllegalStateException("Bu islem geri alinamaz: " + name());
        return doUndo();
    }

    protected abstract Appointment doExecute();

    /** Varsayilan geri alma: onceki durum ve fiyata don, saat kilidine dokunma. */
    protected Appointment doUndo() {
        return receiver.restore(appointmentId, previousStatus, previousPrice, false);
    }
}
