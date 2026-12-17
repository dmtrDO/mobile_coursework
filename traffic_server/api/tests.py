from django.contrib.auth import get_user_model
from rest_framework.test import APITestCase

from .models import Question, TestResult, TheorySection

User = get_user_model()
BASE = "/api/v1/"


def result_payload(correct=18, wrong=2, **extra):
    data = {
        "timestamp": 1700000000000,
        "totalQuestions": correct + wrong,
        "correctCount": correct,
        "wrongCount": wrong,
        "testType": "EXAM",
        "timeSpentSeconds": 300,
    }
    data.update(extra)
    return data


class ApiTestBase(APITestCase):
    def register(self, email="a@b.com", password="1234", **extra):
        body = {"email": email, "passwordHash": password}
        body.update(extra)
        return self.client.post(BASE + "auth/register", body, format="json")

    def authorize(self, email="a@b.com", password="1234"):
        response = self.register(email, password)
        self.client.credentials(HTTP_AUTHORIZATION="Token " + response.data["token"])
        return response.data["userId"]


class AuthTests(ApiTestBase):
    def test_register_returns_token_and_creates_user(self):
        response = self.register(displayName="Dmytro")
        self.assertEqual(response.status_code, 201)
        self.assertTrue(response.data["token"])
        self.assertEqual(response.data["displayName"], "Dmytro")
        self.assertTrue(User.objects.filter(username="a@b.com").exists())

    def test_register_uses_email_prefix_when_name_is_missing(self):
        response = self.register(email="student@kpi.ua")
        self.assertEqual(response.data["displayName"], "student")

    def test_register_duplicate_email_returns_409(self):
        self.register()
        response = self.register(email="A@B.com")
        self.assertEqual(response.status_code, 409)

    def test_register_short_password_returns_400(self):
        response = self.register(password="123")
        self.assertEqual(response.status_code, 400)

    def test_register_invalid_email_returns_400(self):
        response = self.register(email="not-an-email")
        self.assertEqual(response.status_code, 400)

    def test_password_is_stored_hashed(self):
        self.register()
        user = User.objects.get(username="a@b.com")
        self.assertNotEqual(user.password, "1234")
        self.assertTrue(user.check_password("1234"))

    def test_login_success_returns_token(self):
        self.register()
        response = self.client.post(
            BASE + "auth/login",
            {"email": "a@b.com", "passwordHash": "1234"},
            format="json",
        )
        self.assertEqual(response.status_code, 200)
        self.assertTrue(response.data["token"])

    def test_login_wrong_password_returns_401(self):
        self.register()
        response = self.client.post(
            BASE + "auth/login",
            {"email": "a@b.com", "passwordHash": "wrong-password"},
            format="json",
        )
        self.assertEqual(response.status_code, 401)

    def test_delete_account_removes_user_and_results(self):
        self.authorize()
        self.client.post(BASE + "results", result_payload(), format="json")
        self.assertEqual(TestResult.objects.count(), 1)

        response = self.client.delete(BASE + "auth/account")

        self.assertEqual(response.status_code, 204)
        self.assertFalse(User.objects.filter(username="a@b.com").exists())
        self.assertEqual(TestResult.objects.count(), 0)

    def test_delete_account_without_token_returns_401(self):
        response = self.client.delete(BASE + "auth/account")
        self.assertEqual(response.status_code, 401)


class QuestionTests(ApiTestBase):
    def setUp(self):
        for i in range(1, 4):
            Question.objects.create(
                id=i,
                section_number=1 if i < 3 else 2,
                section_title="Розділ",
                ticket_number=1 if i < 3 else 2,
                question_text=f"Питання {i}",
                options=["a", "b"],
                correct_answer_index=0,
            )

    def test_questions_are_public(self):
        response = self.client.get(BASE + "questions")
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.data), 3)

    def test_filter_by_ticket_number(self):
        response = self.client.get(BASE + "questions", {"ticketNumber": 2})
        self.assertEqual(len(response.data), 1)
        self.assertEqual(response.data[0]["id"], 3)

    def test_filter_by_section_id(self):
        response = self.client.get(BASE + "questions", {"sectionId": 1})
        self.assertEqual(len(response.data), 2)

    def test_invalid_ticket_number_returns_400(self):
        response = self.client.get(BASE + "questions", {"ticketNumber": "abc"})
        self.assertEqual(response.status_code, 400)

    def test_question_fields_match_client_contract(self):
        response = self.client.get(BASE + "questions")
        expected = {
            "id", "sectionId", "sectionTitle", "ticketNumber", "questionText",
            "imageUrl", "options", "correctAnswerIndex", "explanation",
        }
        self.assertEqual(set(response.data[0].keys()), expected)


class TheoryTests(ApiTestBase):
    def test_theory_is_public_and_ordered(self):
        TheorySection.objects.create(section_number=2, title="Б")
        TheorySection.objects.create(section_number=1, title="А")
        response = self.client.get(BASE + "theory")
        self.assertEqual(response.status_code, 200)
        self.assertEqual([s["sectionNumber"] for s in response.data], [1, 2])


class ResultTests(ApiTestBase):
    def test_results_require_token(self):
        self.assertEqual(self.client.get(BASE + "results").status_code, 401)
        response = self.client.post(BASE + "results", result_payload(), format="json")
        self.assertEqual(response.status_code, 401)

    def test_create_result_returns_201_and_binds_to_user(self):
        user_id = self.authorize()
        response = self.client.post(BASE + "results", result_payload(), format="json")
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.data["userId"], user_id)

    def test_is_passed_is_calculated_by_server(self):
        self.authorize()
        passed = self.client.post(
            BASE + "results", result_payload(correct=18, wrong=2, isPassed=False), format="json"
        )
        failed = self.client.post(
            BASE + "results", result_payload(correct=17, wrong=3, isPassed=True), format="json"
        )
        self.assertTrue(passed.data["isPassed"])
        self.assertFalse(failed.data["isPassed"])

    def test_counts_must_match_total(self):
        self.authorize()
        payload = result_payload()
        payload["totalQuestions"] = 25
        response = self.client.post(BASE + "results", payload, format="json")
        self.assertEqual(response.status_code, 400)

    def test_user_id_in_body_is_ignored(self):
        user_id = self.authorize()
        response = self.client.post(
            BASE + "results", result_payload(userId=9999), format="json"
        )
        self.assertEqual(response.data["userId"], user_id)

    def test_results_are_isolated_between_users(self):
        self.authorize(email="first@b.com")
        self.client.post(BASE + "results", result_payload(), format="json")

        self.client.credentials()
        self.authorize(email="second@b.com")
        response = self.client.get(BASE + "results")

        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.data), 0)

    def test_user_sees_only_own_results(self):
        self.authorize()
        self.client.post(BASE + "results", result_payload(), format="json")
        self.client.post(BASE + "results", result_payload(correct=15, wrong=5), format="json")
        response = self.client.get(BASE + "results")
        self.assertEqual(len(response.data), 2)
