from argparse import ArgumentParser
from pathlib import Path
from threading import Event
from uuid import uuid4

from aiosmtpd.controller import Controller


class Mailbox:
    def __init__(self, directory):
        self.directory = directory

    async def handle_DATA(self, server, session, envelope):
        message_file = self.directory / f"{uuid4()}.eml"
        message_file.write_bytes(envelope.original_content)
        print(f"{message_file.name} -> {', '.join(envelope.rcpt_tos)}", flush=True)
        return "250 Message saved"


def main():
    parser = ArgumentParser(description="Local SMTP mailbox for the AutoService exercise")
    parser.add_argument("--port", type=int, default=1025)
    parser.add_argument("--output", type=Path, default=Path(".runtime/mail"))
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    controller = Controller(Mailbox(args.output), hostname="127.0.0.1", port=args.port)
    controller.start()
    print(f"Listening on 127.0.0.1:{args.port}", flush=True)
    try:
        Event().wait()
    except KeyboardInterrupt:
        pass
    finally:
        controller.stop()


if __name__ == "__main__":
    main()
