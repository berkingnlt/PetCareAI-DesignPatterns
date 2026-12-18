# UML Sınıf Diyagramları

GitHub, aşağıdaki Mermaid diyagramlarını gösterebilir. Dosyalardaki tam nitelikli sınıf adları `backend/src/main/java/com/example/demo/` altındadır.

## State

```mermaid
classDiagram
    class AppointmentState {
      <<interface>>
      +code() String
      +quote(context,price)
      +confirm(context)
      +reject(context)
      +complete(context)
    }
    AppointmentState <|.. PendingState
    AppointmentState <|.. QuotedState
    AppointmentState <|.. ConfirmedState
    AppointmentState <|.. RejectedState
    AppointmentState <|.. CompletedState
    AppointmentContext --> AppointmentState : delegates
    AppointmentContext --> Appointment : changes status
```

## Strategy

```mermaid
classDiagram
    class ClinicSortingStrategy {
      <<interface>>
      +sort(clinics) List
    }
    ClinicSortingStrategy <|.. NameClinicSortStrategy
    ClinicSortingStrategy <|.. RatingClinicSortStrategy
    ClinicSortingStrategy <|.. ReviewCountClinicSortStrategy
    ClinicSortingContext --> ClinicSortingStrategy
    ClinicSortingStrategy ..> ClinicRanking : sorts
    ClinicRankingService --> ClinicSortingContext
```

## Factory Method

```mermaid
classDiagram
    class VaccineSchedule {
      <<interface>>
      +rulesForAgeWeeks(ageWeeks) Map
    }
    class VaccineScheduleCreator {
      <<abstract>>
      +createSchedule() VaccineSchedule
    }
    VaccineScheduleCreator <|-- CatScheduleCreator
    VaccineScheduleCreator <|-- DogScheduleCreator
    VaccineSchedule <|.. CatVaccineSchedule
    VaccineSchedule <|.. DogVaccineSchedule
    CatScheduleCreator ..> CatVaccineSchedule : creates
    DogScheduleCreator ..> DogVaccineSchedule : creates
```

## Facade

```mermaid
classDiagram
    AppointmentController --> AppointmentFacade : calls
    AppointmentFacade --> AppointmentRepository : persists
    AppointmentFacade --> AvailabilityRepository : reserves/releases
    AppointmentFacade --> AppointmentContext : transitions
    AppointmentContext --> AppointmentState : delegates
```

## Command (Aralık 2026)

```mermaid
classDiagram
    class AppointmentCommand {
      <<interface>>
      +execute() Appointment
      +undo() Appointment
      +isUndoable() boolean
      +name() String
    }
    class AbstractAppointmentCommand {
      <<abstract>>
      #previousStatus String
      #previousPrice Double
      #doExecute() Appointment
      #doUndo() Appointment
    }
    AppointmentCommand <|.. AbstractAppointmentCommand
    AbstractAppointmentCommand <|-- QuoteAppointmentCommand
    AbstractAppointmentCommand <|-- ConfirmAppointmentCommand
    AbstractAppointmentCommand <|-- RejectAppointmentCommand
    AbstractAppointmentCommand <|-- CompleteAppointmentCommand
    AbstractAppointmentCommand --> AppointmentFacade : receiver
    AppointmentCommandInvoker o--> AppointmentCommand : history stack
    AppointmentController ..> AppointmentCommand : creates
    AppointmentController --> AppointmentCommandInvoker : run / undoLast
```

## Adapter (Aralık 2026)

```mermaid
classDiagram
    class VetAssistant {
      <<interface>>
      +providerName() String
      +isAvailable() boolean
      +ask(context, message) String
    }
    class OpenAiChatClient {
      +createChatCompletion(Map) Map
    }
    class VetFirstAidGuide {
      +search(Set~String~) List~Entry~
    }
    VetAssistant <|.. OpenAiAssistantAdapter
    VetAssistant <|.. FirstAidGuideAdapter
    OpenAiAssistantAdapter --> OpenAiChatClient : adapts
    FirstAidGuideAdapter --> VetFirstAidGuide : adapts
    VetAssistantService --> VetAssistant : uses (ordered list)
    ChatController --> VetAssistantService
```
