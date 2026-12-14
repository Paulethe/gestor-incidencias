using System.Text;
using System.Text.Json.Serialization;
using Aplicacion.Autenticacion;
using Aplicacion.Incidencias;
using Dominio.Excepciones;
using Infraestructura;
using Infraestructura.Seguridad;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.IdentityModel.Tokens;
using Presentacion.Endpoints;

var builder = WebApplication.CreateBuilder(args);

// ---- Composición de dependencias (Presentación es la raíz de composición) ----
var jwt = JwtOpciones.Cargar(builder.Configuration, builder.Environment.IsDevelopment());
builder.Services.AgregarInfraestructura(jwt);
builder.Services.AddScoped<IIncidenciaServicio, IncidenciaServicio>();
builder.Services.AddScoped<IAuthServicio, AuthServicio>();

// Enumerados como texto: "Abierta" / "Resuelta"
builder.Services.ConfigureHttpJsonOptions(o => o.SerializerOptions.Converters.Add(new JsonStringEnumConverter()));

// ---- JWT Bearer ----
builder.Services
    .AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(o =>
    {
        o.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuer = true, ValidIssuer = jwt.Emisor,
            ValidateAudience = true, ValidAudience = jwt.Audiencia,
            ValidateLifetime = true,
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(jwt.Clave)),
            ClockSkew = TimeSpan.Zero // el token expira exactamente a la hora indicada
        };
    });
builder.Services.AddAuthorization();

var app = builder.Build();

// ValidacionException -> 400 con detalle por campo
app.Use(async (ctx, next) =>
{
    try { await next(); }
    catch (ValidacionException ex)
    {
        await Results.ValidationProblem(new Dictionary<string, string[]> { [ex.Campo] = [ex.Message] })
            .ExecuteAsync(ctx);
    }
});

app.UseAuthentication();
app.UseAuthorization();

app.MapGet("/", () => Results.Ok(new { servicio = "Gestor de incidencias API", estado = "ok" })).AllowAnonymous();
app.MapAuth();
app.MapIncidencias();

app.Run();
