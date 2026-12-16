"""Turn the approved beta 3 changelog (markdown, beta3_changelog.md) into the
HTML for CurseForge's changelog boxes, in the same shape as beta 2's:
<h3> section titles, <ul>/<li> bullets (nested where the markdown nests)."""
import html
import re
import sys

src = open(sys.argv[1], encoding="utf-8").read()
start = src.index("**Create: Mint & Machine 1.0.0-beta.3**")
client_md, server_md = src[start:].split("\n---\n")[:2]
client_lines = client_md.strip().split("\n")[1:]          # drop the title line
server_lines = server_md.strip().split("\n")
assert server_lines[0] == "**Server pack changelog (Additional File):**", server_lines[0]
server_lines = server_lines[1:]


def inline(text):
    text = html.escape(text, quote=False)
    text = re.sub(r"`([^`]+)`", r"<code>\1</code>", text)
    text = re.sub(r"\*\*([^*]+)\*\*", r"<strong>\1</strong>", text)
    assert "*" not in text and "`" not in text, text
    return text


def render(lines):
    out, depth = [], 0          # depth = number of open <ul>
    open_li = [False, False, False]
    for line in lines:
        if not line.strip():
            continue
        m = re.match(r"^\*(.+)\*$", line)
        if m and not line.startswith("**"):
            while depth:
                if open_li[depth]:
                    out.append("</li>")
                    open_li[depth] = False
                out.append("</ul>")
                depth -= 1
            out.append("<h3>" + inline(m.group(1)) + "</h3>")
            continue
        m = re.match(r"^( *)- (.*)$", line)
        assert m, repr(line)
        level = len(m.group(1)) // 2 + 1
        while depth < level:
            out.append("<ul>")
            depth += 1
        while depth > level:
            if open_li[depth]:
                out.append("</li>")
                open_li[depth] = False
            out.append("</ul>")
            depth -= 1
        if open_li[depth]:
            out.append("</li>")
        out.append("<li>" + inline(m.group(2)))
        open_li[depth] = True
    while depth:
        if open_li[depth]:
            out.append("</li>")
            open_li[depth] = False
        out.append("</ul>")
        depth -= 1
    # join "<li>text" with its closing "</li>" on one line where there's no nested list
    text = "\n".join(out)
    return re.sub(r"\n</li>", "</li>", text) + "\n"


client_html = render(client_lines)
server_html = render(server_lines)
open("changelogs/pack_1.0.0-beta.3.html", "w", encoding="utf-8").write(client_html)
open("changelogs/pack_1.0.0-beta.3_server.html", "w", encoding="utf-8").write(server_html)
for name, h in (("client", client_html), ("server", server_html)):
    words = len(re.sub(r"<[^>]+>", " ", h).split())
    print(name, len(h), "chars,", h.count("<li>"), "bullets,", h.count("<h3>"), "sections,", words, "words")
