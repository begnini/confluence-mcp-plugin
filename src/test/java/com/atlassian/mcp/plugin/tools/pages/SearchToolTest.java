package com.atlassian.mcp.plugin.tools.pages;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.atlassian.mcp.plugin.ConfluenceRestClient;
import java.util.Map;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class SearchToolTest {

  @Test
  public void searchDoesNotRequestTheStorageBody() throws Exception {
    ConfluenceRestClient client = mock(ConfluenceRestClient.class);
    when(client.getBaseUrl()).thenReturn("https://confluence.example");
    when(client.getRaw(anyString(), anyString()))
        .thenReturn(
            "{\"results\":[{\"excerpt\":\"@@@hl@@@hit@@@endhl@@@\","
                + "\"content\":{\"id\":\"26476606\",\"title\":\"Page\",\"type\":\"page\"}}]}");
    SearchTool tool = new SearchTool(client);

    String json = tool.execute(Map.of("query", "id = 26476606", "limit", 1), "Bearer t");

    ArgumentCaptor<String> path = ArgumentCaptor.forClass(String.class);
    verify(client).getRaw(path.capture(), anyString());
    assertFalse(path.getValue().contains("body.storage"));
    assertTrue(path.getValue().contains("content.space"));
    assertTrue(path.getValue().contains("content.version"));
    assertTrue(json.contains("\"format\":\"excerpt\""));
    assertTrue(json.contains("hit"));
    assertFalse(json.contains("@@@hl@@@"));
  }
}
