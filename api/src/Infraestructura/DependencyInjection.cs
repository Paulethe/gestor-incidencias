using Aplicacion.Autenticacion;
using Aplicacion.Incidencias;
using Infraestructura.Persistencia;
using Infraestructura.Seguridad;
using Microsoft.Extensions.DependencyInjection;

namespace Infraestructura;

public static class DependencyInjection
{
    public static IServiceCollection AgregarInfraestructura(this IServiceCollection services, JwtOpciones jwt)
    {
        services.AddSingleton(jwt);
        services.AddSingleton<IIncidenciaRepositorio, RepositorioIncidenciasEnMemoria>();
        services.AddSingleton<IGeneradorToken, GeneradorJwt>();
        services.AddSingleton<IValidadorCredenciales, ValidadorCredencialesConfig>();
        return services;
    }
}
