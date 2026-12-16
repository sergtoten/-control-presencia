package software.ulpgc.presencia.application.usecase.input;

import software.ulpgc.presencia.application.UseCase;

import java.util.Optional;

public final class MemberIdReader {

    static final String MEMBER_ID = "memberId";

    public static Optional<String> from(UseCase.Input input) {
        return UuidReader.from(input, MEMBER_ID);
    }
}
