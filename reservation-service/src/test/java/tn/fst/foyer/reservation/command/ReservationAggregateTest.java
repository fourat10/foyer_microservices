package tn.fst.foyer.reservation.command;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.fst.foyer.reservation.coreapi.AnnulerPlaceCommand;
import tn.fst.foyer.reservation.coreapi.EtudiantAjouteEvent;
import tn.fst.foyer.reservation.coreapi.EtudiantRetireEvent;
import tn.fst.foyer.reservation.coreapi.ReservationCreeeEvent;
import tn.fst.foyer.reservation.coreapi.ReserverPlaceCommand;

import static org.hamcrest.Matchers.containsString;

/** Tests de l'agrégat sans Spring ni Axon Server : étant donné des événements, quand une commande, alors... */
class ReservationAggregateTest {

    private static final String ID = "12-2026";

    private FixtureConfiguration<ReservationAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ReservationAggregate.class);
    }

    @Test
    void firstStudentOpensTheReservationAndTakesAPlace() {
        fixture.givenNoPriorActivity()
                .when(new ReserverPlaceCommand(ID, 12L, 2, 2026, "11111111"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ReservationCreeeEvent(ID, 12L, 2, 2026),
                        new EtudiantAjouteEvent(ID, "11111111"));
    }

    @Test
    void secondStudentTakesTheLastPlaceOfADoubleRoom() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 2, 2026), new EtudiantAjouteEvent(ID, "11111111"))
                .when(new ReserverPlaceCommand(ID, 12L, 2, 2026, "22222222"))
                .expectEvents(new EtudiantAjouteEvent(ID, "22222222"));
    }

    @Test
    void aFullRoomRefusesAnotherStudent() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 1, 2026), new EtudiantAjouteEvent(ID, "11111111"))
                .when(new ReserverPlaceCommand(ID, 12L, 1, 2026, "22222222"))
                .expectNoEvents()
                .expectException(CommandExecutionException.class)
                .expectExceptionMessage(containsString("complète"))
                .expectExceptionDetails("CHAMBRE_COMPLETE");
    }

    @Test
    void aStudentCannotTakeTwoPlacesInTheSameRoom() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 3, 2026), new EtudiantAjouteEvent(ID, "11111111"))
                .when(new ReserverPlaceCommand(ID, 12L, 3, 2026, "11111111"))
                .expectNoEvents()
                .expectExceptionDetails("DEJA_RESERVEE");
    }

    @Test
    void cancellingFreesThePlace() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 1, 2026), new EtudiantAjouteEvent(ID, "11111111"))
                .when(new AnnulerPlaceCommand(ID, "11111111"))
                .expectEvents(new EtudiantRetireEvent(ID, "11111111"));
    }

    @Test
    void afterACancellationTheRoomAcceptsAStudentAgain() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 1, 2026), new EtudiantAjouteEvent(ID, "11111111"),
                        new EtudiantRetireEvent(ID, "11111111"))
                .when(new ReserverPlaceCommand(ID, 12L, 1, 2026, "22222222"))
                .expectEvents(new EtudiantAjouteEvent(ID, "22222222"));
    }

    @Test
    void cancellingAStudentWithoutAPlaceIsRefused() {
        fixture.given(new ReservationCreeeEvent(ID, 12L, 2, 2026), new EtudiantAjouteEvent(ID, "11111111"))
                .when(new AnnulerPlaceCommand(ID, "99999999"))
                .expectNoEvents()
                .expectExceptionDetails("ETUDIANT_ABSENT");
    }
}
