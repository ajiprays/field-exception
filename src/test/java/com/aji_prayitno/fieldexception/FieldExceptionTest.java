package com.aji_prayitno.fieldexception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.aji_prayitno.fieldexception.config.FieldExceptionAspect;
import com.aji_prayitno.fieldexception.exception.FieldException;
import com.aji_prayitno.fieldexception.model.ErrorFieldBuilder;
import com.aji_prayitno.fieldexception.model.ErrorFieldMessage;
import com.aji_prayitno.fieldexception.provider.FieldNameProvider;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test for Structure FieldException")
class FieldExceptionTest {

	@Mock
	private FieldNameProvider mockFieldNameProvider;
	private FieldExceptionAspect fieldExceptionAspect;

	@BeforeEach
	void setUp() {
		this.fieldExceptionAspect = new FieldExceptionAspect(mockFieldNameProvider);
	}

	@Test
	@DisplayName("Must be success combine multiple-field error from Parent and Child with different message")
	void testCombineMultipleFieldParentAndChild() {
		String nameMsg = "full name is required";
		String postalCodeMsg = "invalid postal code";
		String tagsMsg = "tags cannot be empty";
		
		when(mockFieldNameProvider.getField(TargetDTO.class, "fullName")).thenReturn("full_name");
		when(mockFieldNameProvider.getField(TargetDTO.class, "addressInfo")).thenReturn("address_info");
		when(mockFieldNameProvider.getField(TargetDTO.class, "tags")).thenReturn("tags");
		
		when(mockFieldNameProvider.getField(DetailDTO.class, "postalCode")).thenReturn("postal_code");

		ErrorFieldBuilder childBuilder = ErrorFieldBuilder.from(DetailDTO.class);
		childBuilder.addError("postalCode", postalCodeMsg);

		FieldException childEx = assertThrows(FieldException.class, () -> {
			childBuilder.throwIfErrors(4002);
		});

		ErrorFieldBuilder parentBuilder = ErrorFieldBuilder.from(TargetDTO.class);
		parentBuilder.addError("fullName", nameMsg);
		parentBuilder.addError("addressInfo", childEx);
		parentBuilder.check(() -> true, "tags", 0, tagsMsg);

		FieldException parentFinalEx = assertThrows(FieldException.class, () -> {
			parentBuilder.throwIfErrors(4001);
		});

		fieldExceptionAspect.interceptFieldException(parentFinalEx);

		List<ErrorFieldMessage> finalResult = parentFinalEx.getErrorDetails();


		assertEquals(3, finalResult.size());
		assertEquals(4001, parentFinalEx.getCode());

		assertEquals("full_name", finalResult.get(0).getField().toPathString());
		assertEquals(nameMsg, finalResult.get(0).getMessage());

		assertEquals("address_info.postal_code", finalResult.get(1).getField().toPathString());
		assertEquals(postalCodeMsg, finalResult.get(1).getMessage());
		
		assertEquals("tags[0]", finalResult.get(2).getField().toPathString());
		assertEquals(tagsMsg, finalResult.get(2).getMessage());

	}
}
