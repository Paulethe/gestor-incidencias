using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using Aplicacion.Autenticacion;
using Microsoft.IdentityModel.Tokens;

namespace Infraestructura.Seguridad;

public sealed class GeneradorJwt(JwtOpciones opciones) : IGeneradorToken
{
    public TokenEmitido Generar(string usuario)
    {
        var ahora = DateTime.UtcNow;
        var expira = ahora.AddMinutes(opciones.ExpiracionMinutos);
        var credenciales = new SigningCredentials(
            new SymmetricSecurityKey(Encoding.UTF8.GetBytes(opciones.Clave)),
            SecurityAlgorithms.HmacSha256);

        var claims = new[]
        {
            new Claim(JwtRegisteredClaimNames.Sub, usuario),
            new Claim(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToString())
        };

        var token = new JwtSecurityToken(opciones.Emisor, opciones.Audiencia, claims,
            notBefore: ahora, expires: expira, signingCredentials: credenciales);

        return new TokenEmitido(new JwtSecurityTokenHandler().WriteToken(token), expira);
    }
}
