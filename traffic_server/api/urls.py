from django.urls import path

from . import views

urlpatterns = [
    path("auth/register", views.RegisterView.as_view()),
    path("auth/login", views.LoginView.as_view()),
    path("auth/account", views.DeleteAccountView.as_view()),
    path("theory", views.TheoryListView.as_view()),
    path("questions", views.QuestionListView.as_view()),
    path("results", views.ResultListCreateView.as_view()),
]
