package app.dam.push;

import app.dam.client.ClientZone;
import app.dam.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/push")
public class PushController {

    private final PushService push;

    PushController(PushService push) {
        this.push = push;
    }

    @PutMapping("/token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void register(
            @Valid @RequestBody PushDto.Register request,
            @RequestHeader(value = "X-Timezone", required = false) String timezone) {
        push.register(CurrentUser.id(), request, ClientZone.of(timezone));
    }

    @DeleteMapping("/token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void unregister(@Valid @RequestBody PushDto.Unregister request) {
        push.unregister(CurrentUser.id(), request.token());
    }

    @GetMapping("/settings")
    PushDto.Settings settings() {
        return push.settingsOf(CurrentUser.id());
    }

    @PatchMapping("/settings")
    PushDto.Settings change(@Valid @RequestBody PushDto.Change request) {
        return push.change(CurrentUser.id(), request);
    }
}
