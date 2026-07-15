// TODO 웹서버 (데모) — 단일 파일, 외부 라이브러리 없음, JDK 내장 HttpServer 사용.
// 실행: javac Todo.java && java Todo  →  http://localhost:8080
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Todo {

    // 할 일 하나
    static class Item {
        int id; String title; boolean done;
        Item(int id, String title) { this.id = id; this.title = title; this.done = false; }
    }

    // 인메모리 저장(삽입 순서 유지). 재시작 시 초기화.
    static final Map<Integer, Item> todos = new LinkedHashMap<>();
    static final AtomicInteger seq = new AtomicInteger(0);

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", Todo::handle);  // 모든 경로를 handle로
        server.setExecutor(null);
        server.start();
        System.out.println("TODO 서버 실행: http://localhost:8080  (종료: Ctrl+C)");
    }

    // 메서드 + 경로로 분기
    static void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            if (path.equals("/") && method.equals("GET")) { sendHtml(ex); return; }

            if (path.equals("/api/todos") && method.equals("GET")) {
                sendJson(ex, 200, listJson()); return;
            }

            if (path.equals("/api/todos") && method.equals("POST")) {
                String title = extractTitle(readBody(ex));
                if (title == null || title.isBlank()) {
                    sendJson(ex, 400, "{\"error\":\"title required\"}"); return;
                }
                int id = seq.incrementAndGet();
                Item it = new Item(id, title.trim());
                todos.put(id, it);
                sendJson(ex, 201, itemJson(it)); return;
            }

            if (path.matches("/api/todos/\\d+/toggle") && method.equals("POST")) {
                int id = Integer.parseInt(path.split("/")[3]);
                Item it = todos.get(id);
                if (it == null) { sendJson(ex, 404, "{\"error\":\"not found\"}"); return; }
                it.done = !it.done;
                sendJson(ex, 200, itemJson(it)); return;
            }

            if (path.matches("/api/todos/\\d+") && method.equals("DELETE")) {
                int id = Integer.parseInt(path.split("/")[3]);
                Item removed = todos.remove(id);
                if (removed == null) { sendJson(ex, 404, "{\"error\":\"not found\"}"); return; }
                sendJson(ex, 200, "{\"deleted\":" + id + "}"); return;
            }

            sendJson(ex, 404, "{\"error\":\"no route\"}");
        } catch (Exception e) {
            sendJson(ex, 500, "{\"error\":\"server\"}");
        }
    }

    // 요청 본문 읽기
    static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    // JSON {"title":"..."} 또는 폼 title=... 둘 다 지원
    static String extractTitle(String body) {
        if (body == null) return null;
        body = body.trim();
        if (body.startsWith("{")) {
            int i = body.indexOf("\"title\"");
            if (i < 0) return null;
            int colon = body.indexOf(':', i);
            int q1 = body.indexOf('"', colon + 1);
            if (colon < 0 || q1 < 0) return null;
            StringBuilder sb = new StringBuilder();
            for (int k = q1 + 1; k < body.length(); k++) {
                char c = body.charAt(k);
                if (c == '\\' && k + 1 < body.length()) { sb.append(body.charAt(++k)); continue; }
                if (c == '"') break;
                sb.append(c);
            }
            return sb.toString();
        }
        for (String pair : body.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals("title")) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    // JSON 문자열 escape (수동)
    static String esc(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    static String itemJson(Item it) {
        return "{\"id\":" + it.id + ",\"title\":\"" + esc(it.title) + "\",\"done\":" + it.done + "}";
    }

    static String listJson() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Item it : todos.values()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(itemJson(it));
        }
        return sb.append("]").toString();
    }

    static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] b = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    static void sendHtml(HttpExchange ex) throws IOException {
        byte[] b = PAGE.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(b); }
    }

    // 아주 간단한 화면 (목록 + 추가 폼, fetch로 API 호출)
    static final String PAGE = """
        <!doctype html>
        <html lang="ko"><head><meta charset="utf-8"><title>TODO</title>
        <style>body{font-family:sans-serif;max-width:480px;margin:40px auto}
        li{margin:6px 0}.done{text-decoration:line-through;color:#999}</style>
        </head><body>
        <h1>할 일</h1>
        <form id="f"><input id="t" placeholder="새 할 일" autocomplete="off"><button>추가</button></form>
        <ul id="list"></ul>
        <script>
        const list=document.getElementById('list');
        async function load(){
          const r=await fetch('/api/todos'); const items=await r.json();
          list.innerHTML='';
          for(const it of items){
            const li=document.createElement('li');
            const s=document.createElement('span');
            s.textContent=it.title; if(it.done)s.className='done'; s.style.cursor='pointer';
            s.onclick=async()=>{await fetch('/api/todos/'+it.id+'/toggle',{method:'POST'});load();};
            const d=document.createElement('button'); d.textContent='삭제';
            d.onclick=async()=>{await fetch('/api/todos/'+it.id,{method:'DELETE'});load();};
            li.appendChild(s); li.appendChild(document.createTextNode(' ')); li.appendChild(d);
            list.appendChild(li);
          }
        }
        document.getElementById('f').onsubmit=async(e)=>{
          e.preventDefault();
          const t=document.getElementById('t'); if(!t.value.trim())return;
          await fetch('/api/todos',{method:'POST',headers:{'Content-Type':'application/json'},
            body:JSON.stringify({title:t.value})});
          t.value=''; load();
        };
        load();
        </script>
        </body></html>
        """;
}
