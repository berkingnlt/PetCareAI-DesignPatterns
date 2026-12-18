package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import com.example.demo.patterns.facade.AppointmentFacade;

// GoF Command - ConcreteCommand: randevuyu reddetme / iptal etme.
// Geri alma: onceki durum ve fiyat geri gelir, serbest birakilan saat yeniden kilitlenir.
public class RejectAppointmentCommand extends AbstractAppointmentCommand {
    public RejectAppointmentCommand(AppointmentFacade receiver, Long appointmentId) {
        super(receiver, appointmentId);
    }

    @Override public String name() { return "Reddetme / iptal"; }
    @Override protected Appointment doExecute() { return receiver.changeStatus(appointmentId, "rejected"); }
    @Override protected Appointment doUndo() {
        return receiver.restore(appointmentId, previousStatus, previousPrice, true);
    }
}
