from django.conf import settings
from django.db import models


class Question(models.Model):
    section_number = models.PositiveIntegerField(db_index=True)
    section_title = models.CharField(max_length=300)
    ticket_number = models.PositiveIntegerField(db_index=True)
    question_text = models.TextField()
    image_path = models.CharField(max_length=300, blank=True, default="")
    options = models.JSONField(default=list)
    correct_answer_index = models.PositiveIntegerField()
    explanation = models.TextField(blank=True, default="")

    class Meta:
        ordering = ["id"]

    def __str__(self):
        return f"{self.id}: {self.question_text[:60]}"


class TheorySection(models.Model):
    section_number = models.PositiveIntegerField(unique=True)
    title = models.CharField(max_length=300)
    content = models.TextField(blank=True, default="")
    keywords = models.CharField(max_length=500, blank=True, default="")
    url = models.URLField(max_length=500, blank=True, default="")

    class Meta:
        ordering = ["section_number"]

    def __str__(self):
        return f"{self.section_number}. {self.title}"


class TestResult(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="results"
    )
    timestamp = models.BigIntegerField()  # мілісекунди Unix
    total_questions = models.PositiveIntegerField()
    correct_count = models.PositiveIntegerField()
    wrong_count = models.PositiveIntegerField()
    is_passed = models.BooleanField()
    test_type = models.CharField(max_length=32)
    time_spent_seconds = models.PositiveIntegerField(default=0)

    class Meta:
        ordering = ["-timestamp"]

    def __str__(self):
        return f"{self.user_id}: {self.correct_count}/{self.total_questions}"
