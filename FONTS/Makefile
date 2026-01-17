JAVAC = javac
JAVA = java
RUNNER = org.junit.runner.JUnitCore

SRC = main/
TEST = test/
BIN = ../EXE/main
BIN_TEST = ../EXE

LIBS = lib/*

CP = .:$(LIBS):$(SRC):$(TEST):$(BIN):$(BIN_TEST)

TEST_CLASSES = $(shell find $(TEST) -name "*.java")

all: compile-test

compile-test:
	$(JAVAC) -d $(BIN_TEST) -cp $(CP) $(TEST_CLASSES)
	
run-all-test: compile-test run-test-enquesta run-test-resposta-usuari run-test-pregunta-lliure run-test-pregunta-numerica run-test-pregunta-multiple-choice run-test-pregunta-qualitativa-ordenada run-test-pregunta-qualitativa-no-ordenada run-test-respostaLliure run-test-respostaNumerica run-test-respostaMultipleChoice run-test-respostaQualitativaNoOrdenada run-test-respostaQualitativaOrdenada run-test-contrasenya
	@echo ""
	@echo "All Test Run"
	@echo ""

run-test-enquesta:
	@echo ""
	@echo "Running Enquesta Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.enquesta.EnquestaTest

run-test-resposta-usuari:
	@echo ""
	@echo "Running Resposta Usuari Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.respostaUsuari.RespostaUsuariTest
	
run-test-pregunta-lliure:
	@echo ""
	@echo "Running Pregunta Lliure Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.pregunta.PreguntaLliureTest
	
run-test-pregunta-numerica:
	@echo ""
	@echo "Running Pregunta Numerica Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.pregunta.PreguntaNumericaTest

run-test-pregunta-multiple-choice:
	@echo ""
	@echo "Running Pregunta Multiple Choice Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.pregunta.PreguntaMultipleChoiceTest
	
run-test-pregunta-qualitativa-ordenada:
	@echo ""
	@echo "Running Pregunta Qualitativa Ordenada Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.pregunta.PreguntaQualitativaOrdenadaTest
	
run-test-pregunta-qualitativa-no-ordenada:
	@echo ""
	@echo "Running Pregunta Qualitativa No Ordenada Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.pregunta.PreguntaQualitativaNoOrdenadaTest

run-test-respostaLliure:
	@echo ""
	@echo "Running respostaLliure Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.resposta.RespostaLliureTest

run-test-respostaNumerica:
	@echo ""
	@echo "Running respostaNumerica Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.resposta.RespostaNumericaTest

run-test-respostaMultipleChoice:
	@echo ""
	@echo "Running respostaMultipleChoice Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.resposta.RespostaMultipleChoiceTest

run-test-respostaQualitativaNoOrdenada:
	@echo ""
	@echo "Running respostaQualitativaNoOrdenada Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.resposta.RespostaQualitativaNoOrdenadaTest

run-test-respostaQualitativaOrdenada:
	@echo ""
	@echo "Running respostaQualitativaOrdenada Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.resposta.RespostaQualitativaOrdenadaTest

run-test-contrasenya:
	@echo ""
	@echo "Running contrasenya Test"
	@echo ""
	$(JAVA) -cp $(CP) $(RUNNER) test.contrassenya.ContrasenyaTest

docs:
	doxygen ../DOCS/Doxyfile

clean:
	find .. -name "*.class" -delete
