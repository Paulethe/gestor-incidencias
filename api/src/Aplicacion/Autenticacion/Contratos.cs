namespace Aplicacion.Autenticacion;

public sealed record LoginSolicitud(string? Usuario, string? Password);
public sealed record LoginRespuesta(string Token, DateTime ExpiraEnUtc);
public sealed record TokenEmitido(string Token, DateTime ExpiraEnUtc);

/// <summary>Contrato para validar credenciales (implementado en Infraestructura).</summary>
public interface IValidadorCredenciales
{
    bool Validar(string usuario, string password);
}

/// <summary>Contrato para emitir tokens (implementado en Infraestructura).</summary>
public interface IGeneradorToken
{
    TokenEmitido Generar(string usuario);
}

public interface IAuthServicio
{
    /// <returns>El token emitido, o null si las credenciales no son válidas.</returns>
    LoginRespuesta? IniciarSesion(LoginSolicitud solicitud);
}
