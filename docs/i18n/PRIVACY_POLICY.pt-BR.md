# Política de Privacidade — EVLoad

**Data de Vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**URL da Política Hospedada:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#evload

## 1. Vistorias Elétricas Locais Primeiro
O EVLoad opera offline por padrão. Suas vistorias de painéis elétricos, medições de trechos de circuitos e estimativas de propostas são armazenadas localmente no seu dispositivo usando Android Room e DataStore. Nenhuma conta é necessária para calcular cargas NEC 220.82, dimensionar condutores ou exportar resumos em texto/CSV.

## 2. Permissão de Câmera e Análise de Painel por IA (Opcional)
O EVLoad solicita `android.permission.CAMERA` exclusivamente para permitir que você capture fotos de diretórios de painéis de disjuntores ou faturas de demanda de serviços públicos dentro do HUD do CameraX. As fotos são processadas apenas quando você aciona uma análise. Quando a análise Pro por IA é iniciada online, a imagem selecionada é enviada diretamente para o Firebase AI Logic (`gemini-2.5-flash`) para extrair calibres de disjuntores e cargas; o EVLoad não vende nem compartilha imagens com anunciantes terceiros.

## 3. Login com Google e Sincronização em Nuvem (Opcional)
Se você optar por entrar opcionalmente com o Google nas Configurações para sincronizar vistorias entre dispositivos, a autenticação é gerenciada pelo Google Credential Manager e Firebase Authentication (`evload-3fokw`), e as vistorias sincronizadas são armazenadas em seus registros de Cloud Firestore privados e isolados por inquilino (`evload`). Você pode sair ou excluir vistorias a qualquer momento.

## 4. Google Play Billing
Assinaturas e compras vitalícias no aplicativo são processadas exclusivamente pelo Google Play Billing. O EVLoad nunca coleta ou armazena números de cartões de pagamento.

## 5. Contato
Para dúvidas sobre privacidade ou solicitações de exclusão de dados, entre em contato com `maanindersinghsidhu@gmail.com`.
