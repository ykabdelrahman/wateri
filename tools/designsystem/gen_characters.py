#!/usr/bin/env python3
"""Generate the native vector artwork or an SVG proof sheet (--preview cast.svg)."""
from argparse import ArgumentParser

from characters import coast, ocean, visitors
from characters.emit import write
from characters.widget import draw_widget
from characters.preview import sheet


def main():
    parser = ArgumentParser(description=__doc__)
    parser.add_argument("--preview", help="write a contact sheet instead of the Kotlin paths")
    args = parser.parse_args()
    groups = {**ocean.CAST, **coast.CAST, **visitors.CAST}
    cast = {group: [(make.__name__, make()) for make in artists] for group, artists in groups.items()}
    all_art = [pair for row in cast.values() for pair in row]
    assert all(art.category == group for group, pairs in cast.items() for _, art in pairs)
    assert len({art.id for _, art in all_art}) == len(all_art)
    if args.preview:
        sheet(all_art, args.preview)
    else:
        write(cast)
        draw_widget(ocean.whale())


if __name__ == "__main__":
    main()
