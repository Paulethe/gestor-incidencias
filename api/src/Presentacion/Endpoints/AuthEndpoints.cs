using Aplicacion.Autenticacion;

namespace Presentacion.Endpoints;

public static class AuthEndpoints
{
    public static IEndpointRouteBuilder MapAuth(this IEndpointRouteBuilder app)
    {
        app.MapPost("/api/auth/login", (LoginSolicitud solicitud, IAuthServicio auth) =>
        {
            var respuesta = auth.IniciarSesion(solicitud); // 400 si faltan campos (ValidacionException)
            return respuesta is null
                ? Results.Problem(statusCode: StatusCodes.Status401Unauthorized, title: "Credenciales inválidas")
                : Results.Ok(respuesta);
        })
        .AllowAnonymous()
        .WithTags("Auth");

        return app;
    }
}
