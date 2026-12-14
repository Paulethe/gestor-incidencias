using Aplicacion.Incidencias;

namespace Presentacion.Endpoints;

public static class IncidenciasEndpoints
{
    public static IEndpointRouteBuilder MapIncidencias(this IEndpointRouteBuilder app)
    {
        var g = app.MapGroup("/api/incidencias").RequireAuthorization().WithTags("Incidencias");

        g.MapGet("/", async (IIncidenciaServicio s, CancellationToken ct) =>
            Results.Ok(await s.ListarAsync(ct)));

        g.MapGet("/{id:int}", async (int id, IIncidenciaServicio s, CancellationToken ct) =>
            await s.ObtenerAsync(id, ct) is { } r ? Results.Ok(r) : Results.NotFound());

        g.MapPost("/", async (CrearIncidenciaSolicitud req, IIncidenciaServicio s, CancellationToken ct) =>
        {
            var creada = await s.CrearAsync(req, ct);
            return Results.Created($"/api/incidencias/{creada.Id}", creada);
        });

        g.MapPut("/{id:int}", async (int id, ActualizarIncidenciaSolicitud req, IIncidenciaServicio s, CancellationToken ct) =>
            await s.ActualizarAsync(id, req, ct) is { } r ? Results.Ok(r) : Results.NotFound());

        g.MapPatch("/{id:int}/estado", async (int id, CambiarEstadoSolicitud req, IIncidenciaServicio s, CancellationToken ct) =>
            await s.CambiarEstadoAsync(id, req, ct) is { } r ? Results.Ok(r) : Results.NotFound());

        g.MapDelete("/{id:int}", async (int id, IIncidenciaServicio s, CancellationToken ct) =>
            await s.EliminarAsync(id, ct) ? Results.NoContent() : Results.NotFound());

        return app;
    }
}
