package br.com.estudo.ticket_flow.service;

import br.com.estudo.ticket_flow.dto.LoginRequest;
import br.com.estudo.ticket_flow.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
