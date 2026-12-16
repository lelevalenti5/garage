package garage.service.model;

import lombok.Getter;

@Getter
public class ErroreResponse {
    private final String messaggio;

    public ErroreResponse(String messaggio) {
        this.messaggio = messaggio;
    }
}
