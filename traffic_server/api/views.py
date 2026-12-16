from django.contrib.auth import authenticate, get_user_model
from rest_framework import status
from rest_framework.authtoken.models import Token
from rest_framework.exceptions import ValidationError
from rest_framework.generics import ListAPIView, ListCreateAPIView
from rest_framework.permissions import AllowAny
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import Question, TestResult, TheorySection
from .serializers import (
    AuthRequestSerializer,
    QuestionSerializer,
    TestResultSerializer,
    TheorySerializer,
)

User = get_user_model()


def auth_response(user, http_status=status.HTTP_200_OK):
    token, _ = Token.objects.get_or_create(user=user)
    return Response(
        {
            "token": token.key,
            "userId": user.id,
            "email": user.email,
            "displayName": user.first_name,
        },
        status=http_status,
    )


class RegisterView(APIView):
    authentication_classes = []
    permission_classes = [AllowAny]

    def post(self, request):
        ser = AuthRequestSerializer(data=request.data)
        ser.is_valid(raise_exception=True)
        email = ser.validated_data["email"].strip().lower()
        password = ser.validated_data["passwordHash"]
        name = ser.validated_data.get("displayName") or email.split("@")[0]

        if User.objects.filter(username=email).exists():
            return Response(
                {"detail": "Користувач із таким email вже існує"},
                status=status.HTTP_409_CONFLICT,
            )
        user = User.objects.create_user(
            username=email, email=email, password=password, first_name=name
        )
        return auth_response(user, status.HTTP_201_CREATED)


class LoginView(APIView):
    authentication_classes = []
    permission_classes = [AllowAny]

    def post(self, request):
        ser = AuthRequestSerializer(data=request.data)
        ser.is_valid(raise_exception=True)
        email = ser.validated_data["email"].strip().lower()
        user = authenticate(
            request, username=email, password=ser.validated_data["passwordHash"]
        )
        if user is None:
            return Response(
                {"detail": "Невірний email або пароль"},
                status=status.HTTP_401_UNAUTHORIZED,
            )
        return auth_response(user)


class DeleteAccountView(APIView):
    def delete(self, request):
        request.user.delete()
        return Response(status=status.HTTP_204_NO_CONTENT)


class TheoryListView(ListAPIView):
    authentication_classes = []
    permission_classes = [AllowAny]
    serializer_class = TheorySerializer
    queryset = TheorySection.objects.all()


class QuestionListView(ListAPIView):
    authentication_classes = []
    permission_classes = [AllowAny]
    serializer_class = QuestionSerializer

    def get_queryset(self):
        qs = Question.objects.all()
        for param, field in (
            ("ticketNumber", "ticket_number"),
            ("sectionId", "section_number"),
        ):
            value = self.request.query_params.get(param)
            if value is not None:
                try:
                    qs = qs.filter(**{field: int(value)})
                except ValueError:
                    raise ValidationError({param: "Очікується ціле число"})
        return qs


class ResultListCreateView(ListCreateAPIView):
    serializer_class = TestResultSerializer

    def get_queryset(self):
        return TestResult.objects.filter(user=self.request.user)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)
