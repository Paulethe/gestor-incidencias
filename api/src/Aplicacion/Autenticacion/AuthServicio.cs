using Dominio.Excepciones;

namespace Aplicacion.Autenticacion;

public sealed class AuthServicio(IValidadorCredenciales validador, IGeneradorToken generador) : IAuthServicio
{
    public LoginRespuesta? IniciarSesion(LoginSolicitud s)
    {
        if (string.IsNullOrWhiteSpace(s.Usuario))
            throw new ValidacionException("usuario", "El campo 'usuario' es obligatorio.");
        if (string.IsNullOrWhiteSpace(s.Password))
            throw new ValidacionException("password", "El campo 'password' es obligatorio.");

        if (!validador.Validar(s.Usuario.Trim(), s.Password)) return null;

        var t = generador.Generar(s.Usuario.Trim());
        return new LoginRespuesta(t.Token, t.ExpiraEnUtc);
    }
}
