"""Zips the contents of a folder (deflate, no top-level folder) for platforms without `zip`.
Standard library only. Usage: python scripts/zip_dir.py <folder> <output.zip>"""
import os
import sys
import zipfile

folder, output = sys.argv[1:3]
with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
    for directory, _, files in os.walk(folder):
        for name in sorted(files):
            path = os.path.join(directory, name)
            archive.write(path, os.path.relpath(path, folder).replace(os.sep, "/"))
print(output)
