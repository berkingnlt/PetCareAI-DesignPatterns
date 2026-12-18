package com.example.demo.patterns.command;

import com.example.demo.model.Appointment;
import com.example.demo.patterns.facade.AppointmentFacade;

// GoF Command - ConcreteCommand: muayeneyi tamamlandi olarak isaretleme (confirmed -> completed).
// Geri alma: yanlislikla tamamlanan randevu tekrar "confirmed" olur.
public class CompleteAppointmentCommand extends AbstractAppointmentCommand {
    public CompleteAppointmentCommand(AppointmentFacade receiver, Long appointmentId) {
        super(receiver, appointmentId);
    }

    @Override public String name() { return "Muayene tamamlandı"; }
    @Override protected Appointment doExecute() { return receiver.changeStatus(appointmentId, "completed"); }
}
