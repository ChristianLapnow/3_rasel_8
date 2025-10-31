package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.java_websocket.handshake.ServerHandshake;

import java.util.Iterator;

/**
 * ChatActivity handles the chat interface where users can send and receive messages
 * using a WebSocket connection.
 */
public class ChatActivity extends AppCompatActivity implements WebSocketListener{

    private Button sendBtn;
    private Button clearBtn;
    private EditText msgEtx;
    private TextView msgTv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        /* initialize UI elements */
        sendBtn = (Button) findViewById(R.id.sendBtn);
        clearBtn = (Button) findViewById(R.id.chat_clear_button);
        msgEtx = (EditText) findViewById(R.id.msgEdt);
        msgTv = (TextView) findViewById(R.id.tx1);

        /* connect this activity to the websocket instance */
        WebSocketManager.getInstance().setWebSocketListener(ChatActivity.this);

        /* send button listener */
        sendBtn.setOnClickListener(v -> {
            try {
                // send message
                WebSocketManager.getInstance().sendMessage(msgEtx.getText().toString());
                //clear text box once the msg is sent
                msgEtx.setText("");
            } catch (Exception e) {
                Log.d("ExceptionSendMessage:", e.getMessage().toString());
            }
        });

        /* clear button listener */
        clearBtn.setOnClickListener(v -> {
            msgTv.setText("The conversation will appear here:");
        });
    }


    /**
     * Called when a message is received from the WebSocket.
     * This method ensures that UI updates happen on the main thread.
     */
    @Override
    public void onWebSocketMessage(String message) {
        /**
         * In Android, all UI-related operations must be performed on the main UI thread
         * to ensure smooth and responsive user interfaces. The 'runOnUiThread' method
         * is used to post a runnable to the UI thread's message queue, allowing UI updates
         * to occur safely from a background or non-UI thread.
         */


        runOnUiThread(() -> {
            CharSequence newMsgSpannable = makeSpannableMessage(message);

            CharSequence s = msgTv.getText();
            SpannableStringBuilder builder;
            if (s instanceof SpannableStringBuilder) {
                builder = (SpannableStringBuilder) s;
            } else {
                builder = new SpannableStringBuilder(s);
            }

            if (builder.length() > 0 )
                builder.append("\n");

            builder.append(newMsgSpannable);
            msgTv.setText(builder, TextView.BufferType.SPANNABLE); // preserve spans
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    /**
     * Called when the WebSocket connection is closed.
     * Displays the closure reason in the TextView.
     *
     * @param code   The status code of the closure
     * @param reason The reason provided for closure
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        String closedBy = remote ? "server" : "local";
        runOnUiThread(() -> {
            String s = msgTv.getText().toString();
            msgTv.setText(s + "---\nconnection closed by " + closedBy + "\nreason: " + reason);
        });
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}


    @Override
    public void onWebSocketError(Exception ex) {}

    private CharSequence makeSpannableMessage(String message){
        SpannableStringBuilder spannable = new SpannableStringBuilder();
        // Color just the name of the sender
        int start = 0; //Start of message
        int end = message.indexOf(":"); // end color at colin
        String justName = message.substring(start, end);
        String justMessage = message.substring(end);

        spannable.append(justName);
        spannable.setSpan(
                new ForegroundColorSpan(Color.parseColor("#ff7105")),
                start, end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        spannable.append(justMessage);
        return spannable;
    }
}