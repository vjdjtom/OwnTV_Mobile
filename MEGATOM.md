# MegaTom TV (Android)

Fork GPLv3 do OwnTV (licenca e avisos preservados em LICENSE). Marca MegaTom TV, fundo #050818, logo: https://megatom.app/brand/

## Plano
- Home descoberta: destaque, em alta, filmes, series, generos; detalhe/trailer/Minha Lista.
- Perfis: 3 gratis / 10 Premium; continuar assistindo; alertas de estreia.
- Android TV: D-pad (app OwnTV). Celular/tablet: OwnTV_Mobile.
- Player OwnTV mantido apenas para fonte propria adicionada pelo utilizador ou midia licenciada/dele. Sem credenciais/fontes embutidas.

## Servidor megatom.app (TODO endpoints)
URL base em local.properties (megatom.baseUrl, megatom.authToken). Endpoints a confirmar/criar no servidor: catalogo, login, perfis, Minha Lista, historico, Premium, alertas. Nao inventar endpoints: interface + TODO ate existirem.

## Build
GitHub Actions workflow megatom-apk.yml compila APK debug e publica artifact. Release assinada: TODO keystore em secrets.
