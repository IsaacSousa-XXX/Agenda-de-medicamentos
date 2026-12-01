# Agenda de Medicamentos

Aplicativo Android em **Java + XML** para cadastrar medicamentos, definir horarios com lembretes e registrar doses tomadas. Projeto desenvolvido para a disciplina de Programacao III, usando recursos vistos em aula e recursos do aparelho.

## Funcionalidades
- Cadastro de medicamentos (nome, dose, forma, observacoes)
- Edicao e exclusao de medicamentos
- Cadastro de horarios e lembretes com notificacao
- Registro de doses tomadas com historico
- Foto do medicamento pela camera
- Gravacao e reproducao de nota de voz
- Captura de localizacao (GPS) ao registrar a dose
- Confirmacao de dose ao balancar o celular (giroscopio)
- Busca de informacoes do medicamento na internet (OpenFDA)

## Recursos do aparelho usados
| Recurso | Como foi usado | Permissao / API |
|---|---|---|
| Camera | Tirar foto do medicamento no cadastro | `CAMERA`, `MediaStore.ACTION_IMAGE_CAPTURE` |
| Microfone | Gravar e ouvir nota de voz do medicamento | `RECORD_AUDIO`, `MediaRecorder`, `MediaPlayer` |
| GPS | Salvar latitude/longitude ao registrar dose tomada | `ACCESS_FINE_LOCATION`, `LocationManager` |
| Giroscopio | Balancar o celular para registrar dose rapidamente | `SensorManager`, `Sensor.TYPE_GYROSCOPE` |
| Internet | Buscar informacoes do medicamento na OpenFDA | `INTERNET`, `HttpURLConnection`, API OpenFDA |

## Relacao com conteudos das aulas
- **Activity, XML, Views, eventos**: `setContentView`, `findViewById`, `setOnClickListener`, `Toast`
- **Cadastro/CRUD com SQLite**: `SQLiteOpenHelper`, `ContentValues`, `insert/query/update/delete`, `Cursor`, DAO e Model
- **Navegacao e dados entre telas**: `Intent` explicita, `putExtra`/`Serializable`, recarregar lista em `onResume`
- **Camera**: captura por Intent e exibicao da imagem
- **Lembretes/Notificacoes**: `NotificationChannel`, `NotificationCompat.Builder`, `NotificationManager`, `PendingIntent`, `AlarmManager`
- **GPS e sensores**: `LocationManager`/`LocationListener`, `SensorManager`/`SensorEventListener`, registro no `onResume` e remocao no `onPause`
- **Internet**: requisicao HTTP real e tratamento de resposta JSON

## Tecnologias
- Java
- Android Studio (projeto compativel com Gradle 8.0 / AGP 8.1.0)
- XML
- SQLiteOpenHelper
- AndroidX / Material

## Como abrir no Android Studio
1. Abra o Android Studio.
2. Clique em **Open** e selecione a pasta do projeto: `C:\Users\Usuario\Desktop\projeto final prog 3`.
3. Aguarde o Gradle Sync terminar.
4. Execute em um emulador ou aparelho fisico Android (recomendado aparelho fisico para testar camera, microfone, GPS e giroscopio).

## Permissoes
Declaradas no `AndroidManifest.xml` e solicitadas em tempo de execucao quando necessario:
- `CAMERA`
- `RECORD_AUDIO`
- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`
- `POST_NOTIFICATIONS`
- `INTERNET`
- `SCHEDULE_EXACT_ALARM`
- `RECEIVE_BOOT_COMPLETED`

## Estrutura principal
- `app/src/main/java/com/isaac/agendamedicamentos/` - Activities e receiver
- `model/` - modelos (`Medicamento`, `Horario`, `RegistroDose`)
- `db/` - `BancoHelper` e DAOs (SQLite)
- `util/` - agendamento de alarmes
- `app/src/main/res/layout/` - telas XML
- `app/src/main/AndroidManifest.xml` - permissoes e componentes

## Observacoes
- A busca na internet usa a API publica OpenFDA; alguns nomes podem nao retornar resultado dependendo do termo buscado.
- O giroscopio registra a dose do primeiro medicamento da lista quando detecta um balanco (para demonstracao do sensor).
- Em aparelhos/emuladores sem sensor ou sem GPS/camera/microfone, o app trata a ausencia com mensagens.

## Repositorio
https://github.com/IsaacSousa-XXX/Agenda-de-medicamentos.git
