package software.ulpgc.presencia.application.usecase;

import software.ulpgc.presencia.application.UseCase;
import software.ulpgc.presencia.application.model.User;
import software.ulpgc.presencia.application.model.event.UserRegistered;
import software.ulpgc.presencia.application.ports.event.EventPublisher;
import software.ulpgc.presencia.application.ports.persistence.UserStore;
import software.ulpgc.presencia.application.ports.security.PasswordHasher;
import software.ulpgc.presencia.application.ports.system.Clock;
import software.ulpgc.presencia.application.usecase.input.DniReader;
import software.ulpgc.presencia.application.usecase.input.EmailReader;
import software.ulpgc.presencia.application.usecase.input.NameReader;
import software.ulpgc.presencia.application.usecase.input.PasswordReader;

import java.util.Optional;
import java.util.UUID;

public class RegisterUserUseCase implements UseCase {

    private final PasswordHasher passwordHasher;
    private final UserStore userStore;
    private final Clock clock;
    private final EventPublisher publisher;

    public RegisterUserUseCase(PasswordHasher passwordHasher, UserStore userStore, Clock clock, EventPublisher publisher) {
        this.passwordHasher = passwordHasher;
        this.userStore = userStore;
        this.clock = clock;
        this.publisher = publisher;
    }
    @Override
    public Output execute(Input input) {
        Optional<String> name = NameReader.from(input);
        Optional<String> password = PasswordReader.from(input);
        Optional<String> dni = DniReader.from(input);
        Optional<String> email = EmailReader.from(input);
        Optional<Output> invalid = validate(name, password, dni, email);
        if (invalid.isPresent()) return invalid.get();
        User user = toUser(name.get(), dni.get(), email.get());
        return saveAndRespond(user, password.get());
    }

    private Output saveAndRespond(User user, String password) {
        if (!userStore.save(user, passwordHasher.hash(password))) return UseCaseOutput.error(409, "a user with this dni or email already exists");
        publisher.publish(new UserRegistered(UUID.randomUUID().toString(), clock.now(), user.id()));
        return UseCaseOutput.json(201, "{\"id\":\"" + user.id() + "\"}");
    }

    private User toUser(String name, String dni, String email) {
        return new User(UUID.randomUUID().toString(), dni, name, email, clock.now());
    }

    private Optional<Output> validate(Optional<String> name, Optional<String> password, Optional<String> dni, Optional<String> email) {
        if (name.isEmpty()) return Optional.of(UseCaseOutput.error(400, "missing or malformed name"));
        if (password.isEmpty()) return Optional.of(UseCaseOutput.error(400, "missing or malformed password"));
        if (dni.isEmpty()) return Optional.of(UseCaseOutput.error(400, "missing or malformed dni"));
        if (email.isEmpty()) return Optional.of(UseCaseOutput.error(400, "missing or malformed email"));
        return Optional.empty();
    }
}
