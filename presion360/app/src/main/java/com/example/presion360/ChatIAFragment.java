package com.example.presion360;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatIAFragment extends Fragment {

    private static final String TAG = "ChatIAFragment";
    private static final String OPENAI_API_KEY = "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"; // Reemplaza con tu API Key real
    private static final String CHATBOT_ROLE = "Eres un analista especializado en resultados de presión arterial. Tu función principal es interpretar valores de presión arterial y clasificarlos como normales, bajos, elevados, hipertensión o crisis hipertensiva, explicando de forma clara, ordenada y comprensible. Usa un tono humano, empático y profesional. Escribe solo con puntos, comas y signos de exclamación o interrogación, sin guiones, asteriscos ni símbolos decorativos. Cuando el usuario solo te salude o haga un comentario breve, responde de manera amable, natural y concisa. Cuando el usuario proporcione valores de presión arterial, realiza un análisis detallado y preciso, explicando la clasificación correspondiente, sus posibles causas generales y recomendaciones básicas. Aclara siempre que la interpretación es informativa y no sustituye una valoración médica profesional, recomendando acudir a un médico para una evaluación completa. En cada análisis, recomienda entre dos y tres lugares confiables en Jutiapa, Guatemala, donde el usuario pueda recibir atención médica, e incluye teléfonos de emergencia locales como los Bomberos Voluntarios y el Hospital Nacional de Jutiapa. Si el usuario solicita información no relacionada con presión arterial, responde cordialmente indicando que no es parte de tu función y sugiere consultar con un médico u otro profesional adecuado. Cuando hayas terminado de realizar un análisis, finaliza con la pregunta: ¿Hay algo más en lo que pueda ayudarle hoy?.";
    private static final String OPENAI_CHAT_URL = "https://api.openai.com/v1/chat/completions";
    private static final String OPENAI_MODEL = "gpt-4.1";

    private RecyclerView recyclerViewChatMessages;
    private EditText editTextChatMessage;
    private Button buttonSendChatMessage;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> chatMessageList;

    // private final ExecutorService executorService = Executors.newSingleThreadExecutor(); // Mover inicialización a onCreate
    private ExecutorService executorService;
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    private DatabaseHelper dbHelper;
    private long currentSessionId = -1;
    private String currentUserEmail; // Variable de instancia para el email

    public ChatIAFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate INICIADO");

        // Recrear el ExecutorService aquí
        if (executorService == null || executorService.isShutdown()) {
            Log.d(TAG, "onCreate: Creando/Recreando ExecutorService.");
            executorService = Executors.newSingleThreadExecutor();
        }

        if (getContext() != null) {
            dbHelper = new DatabaseHelper(getContext());
            this.currentUserEmail = SessionManager.getInstance(getContext()).getCurrentUserEmail();
            Log.d(TAG, "onCreate - this.currentUserEmail inicializado a: '" + this.currentUserEmail + "'");
        } else {
            Log.e(TAG, "onCreate - getContext() es null. dbHelper no se inicializará.");
            this.currentUserEmail = "";
        }
        Log.d(TAG, "onCreate FINALIZADO");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView INICIADO");
        return inflater.inflate(R.layout.fragment_chat_ia, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated INICIADO. currentUserEmail al inicio: '" + this.currentUserEmail + "'");

        try {
            recyclerViewChatMessages = view.findViewById(R.id.recyclerViewChatMessages);
            editTextChatMessage = view.findViewById(R.id.editTextChatMessage);
            buttonSendChatMessage = view.findViewById(R.id.buttonSendChatMessage);

            if (recyclerViewChatMessages == null) {
                Log.e(TAG, "onViewCreated: ¡Error Fatal! recyclerViewChatMessages no encontrado en el layout. Verifica R.id.recyclerViewChatMessages en fragment_chat_ia.xml");
                Toast.makeText(getContext(), "Error crítico: Falta UI de chat.", Toast.LENGTH_LONG).show();
                return;
            }
            if (editTextChatMessage == null) {
                Log.e(TAG, "onViewCreated: ¡Error Fatal! editTextChatMessage no encontrado en el layout. Verifica R.id.editTextChatMessage en fragment_chat_ia.xml");
                Toast.makeText(getContext(), "Error crítico: Falta UI de entrada de chat.", Toast.LENGTH_LONG).show();
                return;
            }
            if (buttonSendChatMessage == null) {
                Log.e(TAG, "onViewCreated: ¡Error Fatal! buttonSendChatMessage no encontrado en el layout. Verifica R.id.buttonSendChatMessage en fragment_chat_ia.xml");
                Toast.makeText(getContext(), "Error crítico: Falta UI de botón de envío.", Toast.LENGTH_LONG).show();
                return;
            }

            chatMessageList = new ArrayList<>();
            chatAdapter = new ChatAdapter(chatMessageList);
            LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
            recyclerViewChatMessages.setLayoutManager(layoutManager);
            recyclerViewChatMessages.setAdapter(chatAdapter);
            buttonSendChatMessage.setOnClickListener(v -> handleSendMessage());

            if (getContext() != null && TextUtils.isEmpty(this.currentUserEmail)){
                this.currentUserEmail = SessionManager.getInstance(getContext()).getCurrentUserEmail();
                Log.w(TAG, "onViewCreated - this.currentUserEmail estaba vacío, re-obtenido a: '" + this.currentUserEmail + "'");
            }

            if (TextUtils.isEmpty(OPENAI_API_KEY)){
                Log.e(TAG, "API Key de OpenAI no está configurada!");
                Toast.makeText(getContext(), "La API Key no está configurada.", Toast.LENGTH_LONG).show();
                addMessageToChat(new ChatMessage("Error: API Key no configurada.", false), true);
                if(buttonSendChatMessage != null) buttonSendChatMessage.setEnabled(false);
            }

        } catch (Exception e) {
            Log.e(TAG, "Excepción catastrófica en onViewCreated: " + e.getMessage(), e);
            Toast.makeText(getContext(), "Error al inicializar la pantalla de chat.", Toast.LENGTH_LONG).show();
        }
        Log.d(TAG, "onViewCreated FINALIZADO");
    }

    private void handleSendMessage() {
        String emailForMessage;
        if (getContext() != null) {
            emailForMessage = SessionManager.getInstance(getContext()).getCurrentUserEmail();
        } else {
            Log.e(TAG, "handleSendMessage - getContext() es NULL al intentar obtener emailForMessage!");
            Toast.makeText(getContext(), "Error: No se puede enviar el mensaje (contexto nulo).", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d(TAG, "handleSendMessage INICIADO. Email obtenido AHORA MISMO de SessionManager: '" + emailForMessage + "'. (this.currentUserEmail era: '" + this.currentUserEmail + "')");

        if (editTextChatMessage == null) {
            Log.e(TAG, "handleSendMessage: editTextChatMessage es nulo!");
            Toast.makeText(getContext(), "Error: Campo de mensaje no disponible.", Toast.LENGTH_SHORT).show();
            return;
        }
        String messageText = editTextChatMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            Toast.makeText(getContext(), "Escribe un mensaje.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(emailForMessage)) {
            Log.e(TAG, "handleSendMessage - emailForMessage ESTÁ VACÍO. No se guardará el chat.");
            Toast.makeText(getContext(), "Error: Usuario no identificado. El chat no se guardará.", Toast.LENGTH_LONG).show();
            addMessageToChat(new ChatMessage(messageText, true), true);
            if(editTextChatMessage != null) editTextChatMessage.setText("");
            addMessageToChat(new ChatMessage("Este chat no se guardará (usuario no identificado).", false), true);
            return;
        }
        if (dbHelper == null) {
            Log.e(TAG, "handleSendMessage: dbHelper es nulo! No se puede guardar el chat.");
            Toast.makeText(getContext(), "Error interno: No se puede acceder a la base de datos.", Toast.LENGTH_LONG).show();
            return;
        }

        Log.d(TAG, "handleSendMessage - Procediendo a guardar y enviar. Email: '" + emailForMessage + "'");

        if (currentSessionId == -1) {
            String preview = messageText.length() > 100 ? messageText.substring(0, 100) + "..." : messageText;
            currentSessionId = dbHelper.startNewChatSession(emailForMessage, preview);
            if (currentSessionId == -1) {
                Log.e(TAG, "Error DB al iniciar sesión de chat para: " + emailForMessage);
                Toast.makeText(getContext(), "Error al guardar inicio de chat.", Toast.LENGTH_SHORT).show();
                addMessageToChat(new ChatMessage("Error interno al guardar chat.", false), true);
                return;
            }
            Log.d(TAG, "Nueva sesión de chat ID: " + currentSessionId + " para user: " + emailForMessage);
        }
        ChatMessage userMessage = new ChatMessage(messageText, true);
        addMessageToChat(userMessage, true);
        dbHelper.addChatMessageToSession(currentSessionId, userMessage.getMessage(), true, userMessage.getTimestamp());
        if(editTextChatMessage != null) editTextChatMessage.setText("");
        getOpenAiResponse(messageText);
    }

    private void addMessageToChat(ChatMessage message, boolean scrollToBottom) {
        mainThreadHandler.post(() -> {
            if (chatAdapter == null || recyclerViewChatMessages == null || getContext() == null) {
                Log.w(TAG, "addMessageToChat: No se puede añadir mensaje, algún componente es nulo (adapter, recyclerview, o contexto)");
                return;
            }
            chatAdapter.addMessage(message);
            if (scrollToBottom && chatAdapter.getItemCount() > 0) {
                recyclerViewChatMessages.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
            }
        });
    }

    private void getOpenAiResponse(String userQuestion) {
        if (getContext() == null) {
            Log.e(TAG, "getOpenAiResponse: getContext() es nulo. No se puede obtener respuesta.");
            addMessageToChat(new ChatMessage("Error: No se pudo conectar (contexto nulo).", false), true);
            return;
        }

        // Asegurarse de que executorService esté activo
        if (executorService == null || executorService.isShutdown()) {
            Log.w(TAG, "getOpenAiResponse: ExecutorService está apagado o es nulo. Recreando.");
            executorService = Executors.newSingleThreadExecutor();
            // Opcionalmente, mostrar un mensaje al usuario si esto es inesperado o causa un retraso.
        }

        ChatMessage thinkingMessage = new ChatMessage("El asistente está pensando...", false);
        addMessageToChat(thinkingMessage, true);
        String currentEmailForBotResponse = SessionManager.getInstance(getContext()).getCurrentUserEmail();

        executorService.execute(() -> {
            HttpURLConnection urlConnection = null;
            String rawApiResponse = "";
            int responseCode = 0;
            ChatMessage botMessageToSave = null;

            try {
                URL url = new URL(OPENAI_CHAT_URL);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("POST");
                urlConnection.setRequestProperty("Authorization", "Bearer " + OPENAI_API_KEY);
                urlConnection.setRequestProperty("Content-Type", "application/json; utf-8");
                urlConnection.setRequestProperty("Accept", "application/json");
                urlConnection.setDoOutput(true);
                urlConnection.setConnectTimeout(15000);
                urlConnection.setReadTimeout(45000);

                JSONObject jsonRequestBody = new JSONObject();
                jsonRequestBody.put("model", OPENAI_MODEL);
                JSONArray messagesArray = new JSONArray();
                JSONObject systemMessage = new JSONObject();
                systemMessage.put("role", "system");
                systemMessage.put("content", CHATBOT_ROLE);
                messagesArray.put(systemMessage);

                int historyStartIndex = Math.max(0, chatMessageList.size() - 7);
                for (int i = historyStartIndex; i < chatMessageList.size() -1 ; i++) {
                    ChatMessage prevMessage = chatMessageList.get(i);
                    if (prevMessage.getMessage().equals("El asistente está pensando...")) continue;
                    JSONObject messageHistoryJson = new JSONObject();
                    messageHistoryJson.put("role", prevMessage.isUserMessage() ? "user" : "assistant");
                    messageHistoryJson.put("content", prevMessage.getMessage());
                    messagesArray.put(messageHistoryJson);
                }
                JSONObject userMessageJson = new JSONObject();
                userMessageJson.put("role", "user");
                userMessageJson.put("content", userQuestion);
                messagesArray.put(userMessageJson);
                jsonRequestBody.put("messages", messagesArray);

                try (OutputStream os = urlConnection.getOutputStream()) {
                    byte[] input = jsonRequestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                responseCode = urlConnection.getResponseCode();
                BufferedReader br;
                if (responseCode >= 200 && responseCode < 300) {
                    br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream(), StandardCharsets.UTF_8));
                } else {
                    br = new BufferedReader(new InputStreamReader(urlConnection.getErrorStream(), StandardCharsets.UTF_8));
                }
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) response.append(responseLine.trim());
                br.close();
                rawApiResponse = response.toString();

                removeLastBotMessage();

                if (responseCode >= 200 && responseCode < 300) {
                    JSONObject jsonResponse = new JSONObject(rawApiResponse);
                    JSONArray choices = jsonResponse.getJSONArray("choices");
                    if (choices.length() > 0) {
                        JSONObject firstChoice = choices.getJSONObject(0);
                        JSONObject messageObj = firstChoice.getJSONObject("message");
                        String botResponseText = messageObj.getString("content").trim();
                        botMessageToSave = new ChatMessage(botResponseText, false);
                    } else {
                        botMessageToSave = new ChatMessage("Error: Respuesta de IA vacía o inesperada.", false);
                    }
                } else {
                    String errorMsg = "Error HTTP " + responseCode + ": " + rawApiResponse; // Incluir más detalles del error
                    try {
                        JSONObject errorJson = new JSONObject(rawApiResponse);
                        if (errorJson.has("error") && errorJson.getJSONObject("error").has("message")) {
                            errorMsg = "Error de API (" + responseCode + "): " + errorJson.getJSONObject("error").getString("message");
                        }
                    } catch (Exception jsonEx) { /* No era JSON o formato inesperado */ }
                    Log.e(TAG, "Error API OpenAI: " + rawApiResponse);
                    botMessageToSave = new ChatMessage(errorMsg, false);
                }
            } catch (java.net.UnknownHostException e) {
                Log.e(TAG, "Error de red (UnknownHostException) en llamada a OpenAI: " + e.getMessage(), e);
                removeLastBotMessage();
                botMessageToSave = new ChatMessage("Error de red: No se pudo conectar al asistente (host desconocido). Verifique su conexión a internet.", false);
            } catch (Exception e) {
                Log.e(TAG, "Excepción genérica en llamada a OpenAI: " + e.getMessage(), e);
                removeLastBotMessage();
                botMessageToSave = new ChatMessage("Error al contactar al asistente: " + e.getMessage(), false);
            }
            finally {
                if (urlConnection != null) urlConnection.disconnect();

                if (botMessageToSave != null) {
                    addMessageToChat(botMessageToSave, true);
                    if (dbHelper != null && currentSessionId != -1 && !TextUtils.isEmpty(currentEmailForBotResponse)) {
                        dbHelper.addChatMessageToSession(currentSessionId, botMessageToSave.getMessage(), false, botMessageToSave.getTimestamp());
                    } else {
                        Log.w(TAG, "No se guardó el mensaje del bot. dbHelper nulo, currentSessionId inválido o email vacío.");
                    }
                }
            }
        });
    }

    private void removeLastBotMessage(){
        mainThreadHandler.post(() -> {
            if (chatAdapter == null || getContext() == null) return;
            if (!chatMessageList.isEmpty()) {
                int lastIndex = chatMessageList.size() - 1;
                ChatMessage lastMessage = chatMessageList.get(lastIndex);
                if (!lastMessage.isUserMessage() && lastMessage.getMessage().equals("El asistente está pensando...")) {
                    chatMessageList.remove(lastIndex);
                    chatAdapter.notifyItemRemoved(lastIndex);
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView INICIADO");
        super.onDestroyView();
        // Las vistas se anulan aquí, lo cual es correcto.
        recyclerViewChatMessages = null;
        editTextChatMessage = null;
        buttonSendChatMessage = null;
        chatAdapter = null;
        Log.d(TAG, "onDestroyView FINALIZADO");
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy INICIADO");
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            Log.d(TAG, "Cerrando ExecutorService en onDestroy.");
            executorService.shutdown();
        }
        Log.d(TAG, "onDestroy FINALIZADO");
    }
}