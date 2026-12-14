r"""Run with .venv-piper\Scripts\python.exe -B tools\narrate.py file1.txt file2.txt file3.txt"""
import argparse
import subprocess
import tempfile
import wave
from pathlib import Path

from piper_tts import PiperVoice

ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description="Озвучка текстов UTF-8 из текущей папки или tools/narration")
    parser.add_argument("texts", nargs="+", type=Path)
    parser.add_argument("--out", type=Path, default=ROOT / "backend/audio")
    args = parser.parse_args()
    jobs = {}
    for source in args.texts:
        if source.parent == Path(".") and not source.exists():
            source = ROOT / "tools/narration" / source
        if not source.is_file():
            parser.error(f"Файл не найден: {source}")
        target = args.out / (source.stem + ".mp3")
        try:
            text = source.read_text(encoding="utf-8-sig").strip()
        except UnicodeDecodeError:
            parser.error(f"Сохраните файл в UTF-8: {source}")
        if not text or target in jobs or target.exists():
            parser.error(f"Пустой текст или занятое имя файла: {source}")
        jobs[target] = text

    voice = PiperVoice.load(str(ROOT / ".venv-piper/ru_RU-irina-medium.onnx"))
    args.out.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=args.out) as folder:
        wav = Path(folder) / "speech.wav"
        for target, text in jobs.items():
            with wave.open(str(wav), "wb") as stream:
                voice.synthesize_wav(text, stream)
            mp3 = Path(folder) / "speech.mp3"
            subprocess.run(["ffmpeg", "-v", "error", "-i", str(wav),
                            "-codec:a", "libmp3lame", "-b:a", "96k", str(mp3)], check=True)
            mp3.rename(target)
            print(target)


if __name__ == "__main__":
    main()
