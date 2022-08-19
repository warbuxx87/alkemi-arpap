package com.alkemi.arpap.util;

import static com.alkemi.arpap.conf.Constants.SLACK_ARKANA_TOKEN_ID;
import com.slack.api.Slack;
import com.slack.api.methods.MethodsClient;
import com.slack.api.methods.SlackApiException;
import com.slack.api.methods.request.chat.ChatPostMessageRequest;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;
import java.io.IOException;

public class SlackService {

    public static void postSlackMessage(String msg) {
        try {
            Slack slack = Slack.getInstance();
            MethodsClient methods = slack.methods(SLACK_ARKANA_TOKEN_ID);
            ChatPostMessageRequest request = ChatPostMessageRequest.builder()
                    .channel("#Yield").text(msg).build();
            ChatPostMessageResponse response = methods.chatPostMessage(request);
//            System.out.println(response.toString());
        } catch (IOException iOException) {
            iOException.printStackTrace();
        } catch (SlackApiException slackApiException) {
            slackApiException.printStackTrace();
        }
    }
}
