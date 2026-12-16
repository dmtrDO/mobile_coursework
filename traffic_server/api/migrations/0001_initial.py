
import django.db.models.deletion
from django.conf import settings
from django.db import migrations, models


class Migration(migrations.Migration):

    initial = True

    dependencies = [
        migrations.swappable_dependency(settings.AUTH_USER_MODEL),
    ]

    operations = [
        migrations.CreateModel(
            name="Question",
            fields=[
                (
                    "id",
                    models.BigAutoField(
                        auto_created=True,
                        primary_key=True,
                        serialize=False,
                        verbose_name="ID",
                    ),
                ),
                ("section_number", models.PositiveIntegerField(db_index=True)),
                ("section_title", models.CharField(max_length=300)),
                ("ticket_number", models.PositiveIntegerField(db_index=True)),
                ("question_text", models.TextField()),
                (
                    "image_path",
                    models.CharField(blank=True, default="", max_length=300),
                ),
                ("options", models.JSONField(default=list)),
                ("correct_answer_index", models.PositiveIntegerField()),
                ("explanation", models.TextField(blank=True, default="")),
            ],
            options={
                "ordering": ["id"],
            },
        ),
        migrations.CreateModel(
            name="TheorySection",
            fields=[
                (
                    "id",
                    models.BigAutoField(
                        auto_created=True,
                        primary_key=True,
                        serialize=False,
                        verbose_name="ID",
                    ),
                ),
                ("section_number", models.PositiveIntegerField(unique=True)),
                ("title", models.CharField(max_length=300)),
                ("content", models.TextField(blank=True, default="")),
                ("keywords", models.CharField(blank=True, default="", max_length=500)),
                ("url", models.URLField(blank=True, default="", max_length=500)),
            ],
            options={
                "ordering": ["section_number"],
            },
        ),
        migrations.CreateModel(
            name="TestResult",
            fields=[
                (
                    "id",
                    models.BigAutoField(
                        auto_created=True,
                        primary_key=True,
                        serialize=False,
                        verbose_name="ID",
                    ),
                ),
                ("timestamp", models.BigIntegerField()),
                ("total_questions", models.PositiveIntegerField()),
                ("correct_count", models.PositiveIntegerField()),
                ("wrong_count", models.PositiveIntegerField()),
                ("is_passed", models.BooleanField()),
                ("test_type", models.CharField(max_length=32)),
                ("time_spent_seconds", models.PositiveIntegerField(default=0)),
                (
                    "user",
                    models.ForeignKey(
                        on_delete=django.db.models.deletion.CASCADE,
                        related_name="results",
                        to=settings.AUTH_USER_MODEL,
                    ),
                ),
            ],
            options={
                "ordering": ["-timestamp"],
            },
        ),
    ]
