from rest_framework import serializers

from .models import Question, TestResult, TheorySection

MAX_WRONG_TO_PASS = 2


class AuthRequestSerializer(serializers.Serializer):
    email = serializers.EmailField(max_length=150)
    passwordHash = serializers.CharField(min_length=4, max_length=256, write_only=True)
    displayName = serializers.CharField(
        max_length=150, required=False, allow_blank=True
    )


class QuestionSerializer(serializers.ModelSerializer):
    sectionId = serializers.IntegerField(source="section_number", read_only=True)
    sectionTitle = serializers.CharField(source="section_title", read_only=True)
    ticketNumber = serializers.IntegerField(source="ticket_number", read_only=True)
    questionText = serializers.CharField(source="question_text", read_only=True)
    imageUrl = serializers.CharField(source="image_path", read_only=True)
    correctAnswerIndex = serializers.IntegerField(
        source="correct_answer_index", read_only=True
    )

    class Meta:
        model = Question
        fields = [
            "id",
            "sectionId",
            "sectionTitle",
            "ticketNumber",
            "questionText",
            "imageUrl",
            "options",
            "correctAnswerIndex",
            "explanation",
        ]
        read_only_fields = fields


class TheorySerializer(serializers.ModelSerializer):
    sectionNumber = serializers.IntegerField(source="section_number", read_only=True)

    class Meta:
        model = TheorySection
        fields = ["id", "sectionNumber", "title", "content", "keywords", "url"]
        read_only_fields = fields


class TestResultSerializer(serializers.ModelSerializer):
    userId = serializers.IntegerField(source="user_id", read_only=True)
    totalQuestions = serializers.IntegerField(source="total_questions", min_value=1)
    correctCount = serializers.IntegerField(source="correct_count", min_value=0)
    wrongCount = serializers.IntegerField(source="wrong_count", min_value=0)
    isPassed = serializers.BooleanField(source="is_passed", read_only=True)
    testType = serializers.CharField(source="test_type", max_length=32)
    timeSpentSeconds = serializers.IntegerField(
        source="time_spent_seconds", min_value=0, required=False, default=0
    )

    class Meta:
        model = TestResult
        fields = [
            "id",
            "userId",
            "timestamp",
            "totalQuestions",
            "correctCount",
            "wrongCount",
            "isPassed",
            "testType",
            "timeSpentSeconds",
        ]
        read_only_fields = ["id", "userId", "isPassed"]

    def validate(self, attrs):
        if attrs["correct_count"] + attrs["wrong_count"] != attrs["total_questions"]:
            raise serializers.ValidationError(
                "correctCount + wrongCount має дорівнювати totalQuestions"
            )
        return attrs

    def create(self, validated_data):
        validated_data["is_passed"] = validated_data["wrong_count"] <= MAX_WRONG_TO_PASS
        return super().create(validated_data)
