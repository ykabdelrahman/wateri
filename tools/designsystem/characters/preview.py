"""Optional development proof sheet of empty silhouettes and layered artwork, as SVG."""
from pathlib import Path
from math import ceil


def path(layer):
    color = "#" + layer.color[-6:]
    opacity = int(layer.color[:2], 16)/255 if len(layer.color) == 8 else 1
    style = f'fill="{color}"' if not layer.width else f'fill="none" stroke="{color}" stroke-width="{layer.width}"'
    return f'<path d="{layer.d}" {style} opacity="{opacity:.3f}"/>'


def sheet(arts, filename, columns=4):
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{columns*300}" height="{ceil(len(arts)/columns)*240}" '
           'stroke-linejoin="round" stroke-linecap="round">', '<rect width="100%" height="100%" fill="#DDF6FF"/>']
    for i, (name, art) in enumerate(arts):
        out += [f'<g transform="translate({300*(i%columns)} {240*(i//columns)})">']
        out += [path(p) for p in art.back]
        out += [f'<clipPath id="{name}"><path d="{art.outline}"/></clipPath>', f'<g clip-path="url(#{name})">']
        out += [path(p) for p in art.coat] + ['</g>']
        out += [path(p) for p in art.front] + ['</g>']
    Path(filename).write_text('\n'.join(out) + '\n</svg>\n')
