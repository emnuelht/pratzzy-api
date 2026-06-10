package com.emnuelht.API.Delivery.Constants;

/**
 * Constantes para mensagens de autenticação e validação
 */
public final class AuthMessages {

    // Mensagens de erro genéricas (para não vazar informações)
    public static final String AUTHENTICATION_FAILED = "Falha na autenticação. Verifique suas credenciais.";
    public static final String UNAUTHORIZED_ACCESS = "Acesso não autorizado.";
    public static final String SESSION_EXPIRED = "Sua sessão expirou. Faça login novamente.";
    public static final String INVALID_REQUEST = "Requisição inválida.";

    // Mensagens de token
    public static final String TOKEN_EXPIRED = "Token expirado";
    public static final String TOKEN_INVALID = "Token inválido";
    public static final String REFRESH_TOKEN_EXPIRED = "Refresh token expirado";
    public static final String REFRESH_TOKEN_INVALID = "Refresh token inválido";

    // Mensagens de codigo de verificação
    public static final String VERIFICATION_CODE_SENT = "Código de verificação enviado para o email";
    public static final String VERIFICATION_CODE_INVALID = "Código de verificação inválido";

    // Mensagens de email
    public static final String EMAIL_NOT_VERIFIED = "Email não verificado";
    public static final String EMAIL_ALREADY_EXISTS = "Este email já está cadastrado!";
    public static final String EMAIL_SENT_SUCCESS = "Email enviado com sucesso";
    public static final String EMAIL_SEND_ERROR = "Erro ao enviar email";
    public static final String CODE_INVALID = "Código de verificação inválido";
    public static final String CODE_EXPIRED = "Código de verificação expirado";

    // Mensagens de cadastro
    public static final String CPF_ALREADY_EXISTS = "Este CPF já está cadastrado!";
    public static final String REGISTER_SUCCESS = "Cadastro realizado com sucesso";
    public static final String REGISTER_ERROR = "Erro ao realizar cadastro";

    // Mensagens de validação
    public static final String VALIDATION_ERROR = "Erro na validação dos dados";

    // Mensagens de senha
    public static final String PASSWORD_RESET_SUCCESS = "Senha redefinida com sucesso";
    public static final String PASSWORD_RESET_ERROR = "Erro ao redefinir senha";

    // Rate limiting
    public static final String TOO_MANY_ATTEMPTS = "Muitas tentativas. Tente novamente mais tarde.";

    private AuthMessages() {
        // Classe utilitária - não deve ser instanciada
    }
}
