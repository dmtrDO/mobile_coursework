import json
from pathlib import Path

from django.core.management.base import BaseCommand, CommandError
from django.db import transaction

from api.models import Question, TheorySection

QUESTIONS_PER_TICKET = 20
DEFAULT_URL = "https://zakon.rada.gov.ua/laws/show/1306-2001-%D0%BF"


class Command(BaseCommand):
    help = "Імпортує питання й розділи теорії з questions_full.json та links.txt"

    def add_arguments(self, parser):
        parser.add_argument("--questions", default="questions_full.json")
        parser.add_argument("--links", default="links.txt")

    @transaction.atomic
    def handle(self, *args, **options):
        q_path = Path(options["questions"])
        if not q_path.exists():
            raise CommandError(f"Файл не знайдено: {q_path}")
        raw = json.loads(q_path.read_text(encoding="utf-8"))

        links_path = Path(options["links"])
        links = []
        if links_path.exists():
            links = [
                line.strip()
                for line in links_path.read_text(encoding="utf-8").splitlines()
                if line.strip()
            ]

        Question.objects.all().delete()
        TheorySection.objects.all().delete()

        # id збігається з локальним id клієнта (індекс + 1)
        questions = [
            Question(
                id=idx + 1,
                section_number=q["sectionNumber"],
                section_title=q["sectionTitle"],
                ticket_number=idx // QUESTIONS_PER_TICKET + 1,
                question_text=q["questionText"],
                image_path=q.get("imagePath") or "",
                options=q["options"],
                correct_answer_index=q["correctAnswerIndex"],
            )
            for idx, q in enumerate(raw)
        ]
        Question.objects.bulk_create(questions, batch_size=500)

        sections = {}
        for q in questions:
            info = sections.setdefault(
                q.section_number, {"title": q.section_title, "count": 0}
            )
            info["count"] += 1

        theory = []
        for num in sorted(sections):
            info = sections[num]
            url = links[num - 1] if 0 <= num - 1 < len(links) else DEFAULT_URL
            theory.append(
                TheorySection(
                    section_number=num,
                    title=info["title"],
                    content=f"Кількість питань у базі: {info['count']}.",
                    keywords=info["title"],
                    url=url,
                )
            )
        TheorySection.objects.bulk_create(theory)

        self.stdout.write(
            self.style.SUCCESS(
                f"Імпортовано питань: {len(questions)}, розділів теорії: {len(theory)}"
            )
        )
