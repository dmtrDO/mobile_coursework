from django.contrib import admin

from .models import Question, TestResult, TheorySection

admin.site.register(Question)
admin.site.register(TheorySection)
admin.site.register(TestResult)
