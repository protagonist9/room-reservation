"""Small helpers: read tables from the project documents and turn them into report HTML."""
import glob, html, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
REPO = 'https://github.com/protagonist9/room-reservation'
fig_no = 0
tab_no = 0


def read(path):
    with open(os.path.join(ROOT, path), encoding='utf8') as f:
        return f.read()


def md(text):
    """Inline Markdown to HTML. Relative links become plain text, because the report is read on its own."""
    text = html.escape(text.strip(), quote=False)
    text = re.sub(r'\[([^\]]+)\]\((https?://[^)]+)\)', r'<a href="\2">\1</a>', text)
    text = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', text)
    text = re.sub(r'`([^`]+)`', r'<code>\1</code>', text)
    text = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', text)
    # Requirement and item numbers stay on one line.
    return re.sub(r'(<[^>]*>)|\b((?:UR|SR|NFR|OR|CR|SRL|UC|TC|D|E)-\d+)\b', lambda m: m[1] or f'<span class=n>{m[2]}</span>', text)


def rows(path, first_header):
    """Rows of the Markdown table whose header starts with first_header."""
    lines = read(path).split('\n')
    start = next(i for i, l in enumerate(lines) if l.startswith(first_header))
    out = []
    for line in lines[start:]:
        if not line.startswith('|'):
            break
        out.append([c.strip() for c in line.strip().strip('|').split('|')])
    return [out[0]] + out[2:]


def table(data, caption, widths=None, cls=''):
    global tab_no
    tab_no += 1
    cols = ''.join(f'<col style="width:{w}%">' for w in widths) if widths else ''
    head = ''.join(f'<th>{md(c)}</th>' for c in data[0])
    # Columns that hold only short values are centred, longer text is left-aligned.
    plain = [[re.sub(r'<[^>]+>', '', md(c)) for c in r] for r in data[1:]]
    mid = [cls != 'left' and all(len(r[i]) <= (13 if i else 8) for r in plain) for i in range(len(data[0]))]
    body = ''.join('<tr>' + ''.join(f'<td{" class=mid" if mid[i] else ""}>{md(c)}</td>' for i, c in enumerate(r)) + '</tr>' for r in data[1:])
    return (f'<table class="{cls}"><caption>Table {tab_no}. {md(caption.rstrip('.'))}.</caption><colgroup>{cols}</colgroup>'
            f'<thead><tr>{head}</tr></thead><tbody>{body}</tbody></table>')


def card(data, caption):
    """A two-column table for one use case or test."""
    global tab_no
    tab_no += 1
    body = ''
    for k, v in data:
        cell = '<ol>' + ''.join(f'<li>{md(x)}</li>' for x in v) + '</ol>' if isinstance(v, list) else md(v)
        body += f'<tr><th>{md(k)}</th><td>{cell}</td></tr>'
    return f'<table class="card"><caption>Table {tab_no}. {md(caption.rstrip('.'))}.</caption><tbody>{body}</tbody></table>'


def cols(data, *names):
    idx = [data[0].index(n) for n in names]
    return [[r[i] for i in idx] for r in data]


def tn(k=1):
    return f'Table {tab_no + k}'


def fn(k=1):
    return f'Figure {fig_no + k}'


def svg(code, caption):
    return f'<figure class="drawing">{code}{_caption(caption)}</figure>'


def _caption(text):
    global fig_no
    fig_no += 1
    return f'<figcaption>Figure {fig_no}. {md(text.rstrip('.'))}.</figcaption>'


def figure(name, caption, cls=''):
    return f'<figure class="{cls}"><img src="images/{name}.png">{_caption(caption)}</figure>'


def jira(name, caption, what):
    """Uses images/<name>.png when it exists, otherwise a clearly marked placeholder."""
    if os.path.exists(os.path.join(HERE, 'images', name + '.png')):
        return figure(name, caption)
    return (f'<figure><div class="slot"><b>JIRA SCREENSHOT TO BE ADDED</b><span>{md(what)}</span>'
            f'<code>images/{name}.png</code></div>{_caption(caption)}</figure>')


def diagram(code, caption, cls=''):
    return f'<figure class="diagram {cls}"><pre class="mermaid">{html.escape(code)}</pre>{_caption(caption)}</figure>'


def mermaid(path, n=0):
    return re.findall(r'```mermaid\n(.*?)```', read(path), re.S)[n]


def ul(*items):
    return '<ul>' + ''.join(f'<li>{md(i)}</li>' for i in items) + '</ul>'


def ol(*items):
    return '<ol>' + ''.join(f'<li>{md(i)}</li>' for i in items) + '</ol>'


def p(*paragraphs):
    return ''.join(f'<p>{md(x)}</p>' for x in paragraphs)


def requirements():
    """Every requirement statement in docs/srs: id -> (statement, source, priority, verified by)."""
    found = {}
    for path in sorted(glob.glob(os.path.join(ROOT, 'docs', 'srs', 'SRL-*.md'))):
        head = None
        for line in open(path, encoding='utf8'):
            if not line.startswith('|'):
                head = None
                continue
            c = [x.strip() for x in line.strip().strip('|').split('|')]
            if c[0] == 'ID':
                head = c
            elif head and re.fullmatch(r'(UR|SR|NFR|OR)-\d\d', c[0]):
                r = dict(zip(head, c))
                text = r['Statement']
                if c[0] in found:
                    if text.startswith('Second half: '):
                        o = found[c[0]]
                        text = text[len('Second half: '):]
                        found[c[0]] = (o[0] + ' ' + text[0].upper() + text[1:], o[1], o[2], o[3] + ', ' + r['Verified by'])
                    continue
                found[c[0]] = (text, r['Source'], r['Priority'], r['Verified by'])
    return found
